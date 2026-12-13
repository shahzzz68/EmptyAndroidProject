package com.example.emptyandroidproject.ui.ask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emptyandroidproject.data.GeminiModel
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.TimeSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AskUiState(
  val prompt: String = "",
  val reply: String = "",
  val tokenCount: Int? = null,
  val isStreaming: Boolean = false,
  /** Time from sending to the first text chunk. */
  val ttftMs: Long? = null,
  /** Time from sending to the end of the stream (or to Stop). */
  val totalMs: Long? = null,
  val wasCancelled: Boolean = false,
  val error: String? = null,
)

class AskViewModel(initialPrompt: String = "") : ViewModel() {
  private val model = GeminiModel.model
  private var streamJob: Job? = null

  private val _uiState = MutableStateFlow(AskUiState(prompt = initialPrompt))
  val uiState: StateFlow<AskUiState> = _uiState.asStateFlow()

  fun onPromptChange(newPrompt: String) {
    _uiState.update { it.copy(prompt = newPrompt) }
  }

  fun send() {
    val prompt = _uiState.value.prompt.trim()
    if (prompt.isEmpty() || _uiState.value.isStreaming) return

    _uiState.update {
      it.copy(
        reply = "",
        tokenCount = null,
        ttftMs = null,
        totalMs = null,
        wasCancelled = false,
        error = null,
        isStreaming = true,
      )
    }

    streamJob = viewModelScope.launch {
      val mark = TimeSource.Monotonic.markNow()
      // Count prompt tokens alongside the stream so it doesn't delay the first token.
      val tokens = async {
        runCatching { model.countTokens(prompt).totalTokens }.getOrNull()
          .also { count -> _uiState.update { it.copy(tokenCount = count) } }
      }
      try {
        model.generateContentStream(prompt).collect { chunk ->
          val text = chunk.text
          if (!text.isNullOrEmpty()) {
            _uiState.update {
              it.copy(
                reply = it.reply + text,
                ttftMs = it.ttftMs ?: mark.elapsedNow().inWholeMilliseconds,
              )
            }
          }
        }
        tokens.await()
        _uiState.update {
          it.copy(
            reply = it.reply.ifEmpty { "(no text returned)" },
            totalMs = mark.elapsedNow().inWholeMilliseconds,
            isStreaming = false,
          )
        }
      } catch (e: CancellationException) {
        _uiState.update {
          it.copy(totalMs = mark.elapsedNow().inWholeMilliseconds, wasCancelled = true, isStreaming = false)
        }
        throw e
      } catch (e: Exception) {
        _uiState.update { it.copy(isStreaming = false, error = e.message ?: "Request failed") }
      }
    }
  }

  /** Stops the reply that is streaming; the text received so far is kept. */
  fun cancel() {
    streamJob?.cancel()
  }
}
