package com.example.emptyandroidproject.ui.interview

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.ai.type.GenerateContentResponse
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

/**
 * Runs one interview against Gemini. The ViewModel outlives rotation, so the [Interview] and its
 * history survive too.
 */
class InterviewViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(MockInterviewUiState())
  val uiState: StateFlow<MockInterviewUiState> = _uiState.asStateFlow()

  private var interview: Interview? = null
  private var job: Job? = null
  private var retryAction: (() -> Unit)? = null

  /** The last message sent for scoring; partial final results only count for this exact message. */
  private var finalMessage: String? = null

  fun onTopicSelect(topic: Topic) = _uiState.update { it.copy(selectedTopic = topic) }

  fun onLevelSelect(level: Level) = _uiState.update { it.copy(selectedLevel = level) }

  fun onDraftChange(text: String) = _uiState.update { it.copy(draft = text) }

  fun start(topic: Topic, level: Level) {
    job?.cancel()
    interview = Interview(modelFor(topic.label, level.label))
    finalMessage = null
    _uiState.value = MockInterviewUiState(
      step = InterviewStep.Interview,
      selectedTopic = topic,
      selectedLevel = level,
    )
    sendOpening()
  }

  private fun sendOpening() {
    val interview = interview ?: return
    launchRequest(retry = ::sendOpening) {
      val reply = interview.ask(OPENING, Memory.FULL)
      val text = reply.requireText()
      interview.remember(OPENING, reply)
      _uiState.update {
        it.withUsage(reply.usage()).copy(
          isWaiting = false,
          messages = it.messages + ChatMessage(Speaker.Interviewer, text),
        )
      }
    }
  }

  /** Sends the typed answer. The app counts N; the model is never asked to. */
  fun submit() {
    val state = _uiState.value
    val interview = interview ?: return
    if (!state.canSend) return
    val answer = state.draft.trim()
    val number = state.questionNumber
    val message = "Answer $number of ${state.totalQuestions}: $answer"

    _uiState.update {
      it.copy(messages = it.messages + ChatMessage(Speaker.Candidate, answer), draft = "")
    }
    // On failure: take the bubble back and put the answer back in the box.
    val restore = {
      _uiState.update { it.copy(messages = it.messages.dropLast(1), draft = answer) }
    }

    if (number >= state.totalQuestions) {
      scoreFinal(interview, message, restore)
      return
    }

    launchRequest(retry = ::submit, onFailure = restore) {
      val reply = interview.ask(message, Memory.FULL)
      val text = reply.requireText()
      // Only now, after a good reply, does the turn join the history.
      interview.remember(message, reply)
      _uiState.update {
        it.withUsage(reply.usage()).copy(
          isWaiting = false,
          questionNumber = number + 1,
          messages = it.messages + ChatMessage(Speaker.Interviewer, text),
        )
      }
    }
  }

  /** Answer 5 goes out twice, with full and with short memory. Neither reply is remembered. */
  private fun scoreFinal(interview: Interview, message: String, restore: () -> Unit) {
    if (message != finalMessage) {
      // A different last answer: earlier partial results no longer apply.
      finalMessage = message
      _uiState.update { it.copy(fullMemory = null, lastThreeTurns = null) }
    }
    launchRequest(retry = ::submit, onFailure = restore) {
      val errors = supervisorScope {
        val runs = listOf(Memory.FULL, Memory.LAST_3)
          .filter { memory -> resultFor(memory) == null }
          .map { memory -> async { scoreOnce(interview, message, memory) } }
        runs.mapNotNull { run ->
          try {
            run.await()
            null
          } catch (e: CancellationException) {
            throw e
          } catch (e: Exception) {
            e
          }
        }
      }
      errors.firstOrNull()?.let { throw it }
      _uiState.update { it.copy(isWaiting = false, step = InterviewStep.Scorecard) }
    }
  }

  private suspend fun scoreOnce(interview: Interview, message: String, memory: Memory) {
    val reply = interview.ask(message, memory)
    val text = reply.requireText()
    val usage = reply.usage()
    val result = MemoryResult(reply = text, parsed = parseScorecard(text), inputTokens = usage.input)
    _uiState.update {
      val withUsage = it.withUsage(usage)
      when (memory) {
        Memory.FULL -> withUsage.copy(fullMemory = result)
        Memory.LAST_3 -> withUsage.copy(lastThreeTurns = result)
      }
    }
  }

  private fun resultFor(memory: Memory): MemoryResult? = when (memory) {
    Memory.FULL -> _uiState.value.fullMemory
    Memory.LAST_3 -> _uiState.value.lastThreeTurns
  }

  fun retry() {
    if (_uiState.value.isWaiting) return
    retryAction?.invoke()
  }

  /** Back to Setup, keeping the chosen topic and level. */
  fun newInterview() {
    job?.cancel()
    interview = null
    retryAction = null
    finalMessage = null
    _uiState.update { MockInterviewUiState(selectedTopic = it.selectedTopic, selectedLevel = it.selectedLevel) }
  }

  private fun launchRequest(
    retry: () -> Unit,
    onFailure: () -> Unit = {},
    block: suspend () -> Unit,
  ) {
    retryAction = null
    _uiState.update { it.copy(isWaiting = true, error = null) }
    job = viewModelScope.launch {
      try {
        block()
      } catch (e: CancellationException) {
        throw e
      } catch (e: Exception) {
        onFailure()
        retryAction = retry
        _uiState.update { it.copy(isWaiting = false, error = e.message ?: "The request failed.") }
      }
    }
  }

  private fun GenerateContentResponse.requireText(): String =
    text?.takeIf { it.isNotBlank() } ?: throw IllegalStateException("The interviewer sent an empty reply.")

  private companion object {
    const val OPENING = "I'm ready. Ask question 1."
  }
}
