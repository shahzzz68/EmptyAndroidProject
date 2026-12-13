package com.example.emptyandroidproject.ui.interview

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.emptyandroidproject.ui.theme.EmptyAndroidProjectTheme

// Sample states for previews only. The app never reads them.

private val previewSetup = MockInterviewUiState(selectedTopic = Topic.Compose, selectedLevel = Level.Mid)

private val previewInterview = MockInterviewUiState(
  step = InterviewStep.Interview,
  selectedTopic = Topic.Compose,
  selectedLevel = Level.Mid,
  questionNumber = 3,
  messages = listOf(
    ChatMessage(Speaker.Interviewer, "What triggers a recomposition in Jetpack Compose?"),
    ChatMessage(Speaker.Candidate, "State that a composable reads changes, so Compose re-runs that scope."),
    ChatMessage(Speaker.Interviewer, "Okay. When would you use remember versus rememberSaveable?"),
    ChatMessage(Speaker.Candidate, "remember survives recomposition. rememberSaveable also survives rotation."),
    ChatMessage(Speaker.Interviewer, "How do you keep a LazyColumn smooth when each row loads an image?"),
    ChatMessage(Speaker.Candidate, "Stable keys, fixed image sizes, and loading off the main thread."),
  ),
  isWaiting = true,
  requestInputTokens = listOf(255, 410, 575),
  totalTokens = 1_240,
  costUsd = 0.0009,
)

private val previewScorecard = previewInterview.copy(
  step = InterviewStep.Scorecard,
  questionNumber = 5,
  isWaiting = false,
  fullMemory = MemoryResult(
    reply = "",
    parsed = ParsedScore(
      score = 7,
      strongest = "Answer 2: clear split between recomposition and rotation.",
      weakest = "Answer 4: mixed up derivedStateOf with remember(key).",
      studyNext = "Stability and skipping",
    ),
    inputTokens = 1_120,
  ),
  lastThreeTurns = MemoryResult(
    reply = "",
    parsed = ParsedScore(
      score = 6,
      strongest = "Answer 4: good example.",
      weakest = "Answers 1 and 2 are missing, so I can't judge them.",
      studyNext = "derivedStateOf",
    ),
    inputTokens = 640,
  ),
)

@Composable
private fun PreviewHost(state: MockInterviewUiState) {
  EmptyAndroidProjectTheme {
    MockInterviewContent(
      state = state,
      onBack = {},
      onTopicSelect = {},
      onLevelSelect = {},
      onStart = {},
      onDraftChange = {},
      onSend = {},
      onRetry = {},
      onShare = {},
      onNewInterview = {},
    )
  }
}

@Preview(name = "Setup · light", showBackground = true, showSystemUi = true)
@Composable
private fun SetupLightPreview() = PreviewHost(previewSetup)

@Preview(name = "Setup · dark", showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SetupDarkPreview() = PreviewHost(previewSetup)

@Preview(name = "Interview · light", showBackground = true, showSystemUi = true)
@Composable
private fun InterviewLightPreview() = PreviewHost(previewInterview)

@Preview(name = "Interview · dark", showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun InterviewDarkPreview() = PreviewHost(previewInterview)

@Preview(name = "Scorecard · light", showBackground = true, showSystemUi = true)
@Composable
private fun ScorecardLightPreview() = PreviewHost(previewScorecard)

@Preview(name = "Scorecard · dark", showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ScorecardDarkPreview() = PreviewHost(previewScorecard)
