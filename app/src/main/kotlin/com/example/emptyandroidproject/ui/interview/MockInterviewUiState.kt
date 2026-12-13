package com.example.emptyandroidproject.ui.interview

/** Which of the three Mock Interviewer screens is showing. */
sealed interface InterviewStep {
  data object Setup : InterviewStep
  data object Interview : InterviewStep
  data object Scorecard : InterviewStep
}

enum class Topic(val label: String) {
  Compose("Compose"),
  Coroutines("Coroutines"),
  Architecture("Architecture"),
  Performance("Performance"),
  Testing("Testing"),
}

enum class Level(val label: String) {
  Junior("Junior"),
  Mid("Mid"),
  Senior("Senior"),
}

enum class Speaker { Interviewer, Candidate }

data class ChatMessage(val speaker: Speaker, val text: String)

/** The four lines of a final reply, when all of them were found. */
data class ParsedScore(val score: Int, val strongest: String, val weakest: String, val studyNext: String)

/** One final scoring request: the raw reply, its parsed lines (null if any is missing) and its input tokens. */
data class MemoryResult(val reply: String, val parsed: ParsedScore?, val inputTokens: Int)

/** The whole Mock Interviewer screen in one value. */
data class MockInterviewUiState(
  val step: InterviewStep = InterviewStep.Setup,
  val selectedTopic: Topic? = null,
  val selectedLevel: Level? = null,
  val questionNumber: Int = 1,
  val totalQuestions: Int = TOTAL_QUESTIONS,
  val messages: List<ChatMessage> = emptyList(),
  val draft: String = "",
  val isWaiting: Boolean = false,
  val error: String? = null,
  /** Input tokens of each request, oldest first: one meter bar each. */
  val requestInputTokens: List<Int> = emptyList(),
  /** Input plus output tokens across all requests. */
  val totalTokens: Int = 0,
  val costUsd: Double = 0.0,
  val fullMemory: MemoryResult? = null,
  val lastThreeTurns: MemoryResult? = null,
) {
  val canStart: Boolean get() = selectedTopic != null && selectedLevel != null
  val canSend: Boolean get() = draft.isNotBlank() && !isWaiting

  fun withUsage(usage: Usage) = copy(
    requestInputTokens = requestInputTokens + usage.input,
    totalTokens = totalTokens + usage.input + usage.output,
    costUsd = costUsd + usage.usd,
  )

  companion object {
    const val TOTAL_QUESTIONS = 5
  }
}
