package com.example.emptyandroidproject.ui.interview

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyandroidproject.ui.ask.fieldColors
import com.example.emptyandroidproject.ui.components.AppTopBar
import com.example.emptyandroidproject.ui.components.SectionLabel
import com.example.emptyandroidproject.ui.theme.AnswerGreenDark
import com.example.emptyandroidproject.ui.theme.AnswerGreenLight
import java.util.Locale
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

const val SHARE_FOOTER = "Interviewed by my own AI app · #31DaysOfAndroidAI"

/** Route: owns the ViewModel and hands plain state and callbacks to [MockInterviewContent]. */
@Composable
fun MockInterviewScreen(
  onBack: () -> Unit,
  viewModel: InterviewViewModel = viewModel { InterviewViewModel() },
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  // Back from Interview or Scorecard returns to Setup instead of leaving the screen.
  BackHandler(enabled = state.step != InterviewStep.Setup, onBack = viewModel::newInterview)

  MockInterviewContent(
    state = state,
    onBack = { if (state.step == InterviewStep.Setup) onBack() else viewModel.newInterview() },
    onTopicSelect = viewModel::onTopicSelect,
    onLevelSelect = viewModel::onLevelSelect,
    onStart = {
      val topic = state.selectedTopic
      val level = state.selectedLevel
      if (topic != null && level != null) viewModel.start(topic, level)
    },
    onDraftChange = viewModel::onDraftChange,
    onSend = viewModel::submit,
    onRetry = viewModel::retry,
    onShare = { image ->
      scope.launch {
        try {
          shareScorecardImage(context, image.asAndroidBitmap())
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          Toast.makeText(context, e.message ?: "Couldn't share the image", Toast.LENGTH_SHORT).show()
        }
      }
    },
    onNewInterview = viewModel::newInterview,
  )
}

/** Stateless: draws whichever step [state] says, and reports every user action upward. */
@Composable
internal fun MockInterviewContent(
  state: MockInterviewUiState,
  onBack: () -> Unit,
  onTopicSelect: (Topic) -> Unit,
  onLevelSelect: (Level) -> Unit,
  onStart: () -> Unit,
  onDraftChange: (String) -> Unit,
  onSend: () -> Unit,
  onRetry: () -> Unit,
  onShare: (ImageBitmap) -> Unit,
  onNewInterview: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier,
    topBar = { AppTopBar(title = { Text("Mock Interviewer") }, onBack = onBack) },
  ) { innerPadding ->
    val bodyModifier = Modifier
      .fillMaxSize()
      .padding(innerPadding)
      .consumeWindowInsets(innerPadding)
    when (state.step) {
      InterviewStep.Setup -> SetupStep(state, onTopicSelect, onLevelSelect, onStart, bodyModifier)
      InterviewStep.Interview -> InterviewStepContent(state, onDraftChange, onSend, onRetry, bodyModifier)
      InterviewStep.Scorecard -> ScorecardStep(state, onShare, onNewInterview, bodyModifier)
    }
  }
}

// ---------------------------------------------------------------------------------------------
// Screen 1: Setup
// ---------------------------------------------------------------------------------------------

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SetupStep(
  state: MockInterviewUiState,
  onTopicSelect: (Topic) -> Unit,
  onLevelSelect: (Level) -> Unit,
  onStart: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(modifier = modifier.padding(start = 20.dp, end = 20.dp, bottom = 16.dp)) {
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
        Text("Ready for your interview?", style = MaterialTheme.typography.headlineMedium)
        Text(
          "Pick a topic and a level. You'll get ${state.totalQuestions} questions, then a scorecard.",
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel("Topic")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Topic.entries.forEach { topic ->
            FilterChip(
              selected = state.selectedTopic == topic,
              onClick = { onTopicSelect(topic) },
              label = { Text(topic.label) },
            )
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionLabel("Level")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Level.entries.forEach { level ->
            FilterChip(
              selected = state.selectedLevel == level,
              onClick = { onLevelSelect(level) },
              label = { Text(level.label) },
            )
          }
        }
      }
    }

    Button(
      onClick = onStart,
      enabled = state.canStart,
      shape = MaterialTheme.shapes.medium,
      modifier = Modifier
        .fillMaxWidth()
        .padding(top = 16.dp)
        .height(52.dp),
    ) {
      Text("Start interview")
    }
  }
}

// ---------------------------------------------------------------------------------------------
// Screen 2: Interview
// ---------------------------------------------------------------------------------------------

@Composable
private fun InterviewStepContent(
  state: MockInterviewUiState,
  onDraftChange: (String) -> Unit,
  onSend: () -> Unit,
  onRetry: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val itemCount = state.messages.size + if (state.isWaiting) 1 else 0
  LaunchedEffect(itemCount) {
    if (itemCount > 0) listState.animateScrollToItem(itemCount - 1)
  }

  // imePadding on the whole column keeps the answer box and Send above the keyboard.
  Column(modifier = modifier.imePadding()) {
    Column(
      modifier = Modifier.padding(horizontal = 20.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Text(
        "Question ${state.questionNumber} of ${state.totalQuestions}",
        style = MaterialTheme.typography.titleMedium,
      )
      StepProgress(current = state.questionNumber, total = state.totalQuestions)
      TokenMeter(requestTokens = state.requestInputTokens, totalTokens = state.totalTokens, costUsd = state.costUsd)
    }

    LazyColumn(
      state = listState,
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      itemsIndexed(state.messages, key = { index, _ -> index }) { _, message ->
        MessageBubble(message)
      }
      if (state.isWaiting) {
        item(key = "typing") { TypingBubble() }
      }
    }

    state.error?.let { ErrorRow(message = it, onRetry = onRetry) }

    AnswerBar(
      draft = state.draft,
      canSend = state.canSend,
      onDraftChange = onDraftChange,
      onSend = onSend,
    )
  }
}

/** Five equal segments; the ones up to [current] are filled. */
@Composable
private fun StepProgress(current: Int, total: Int, modifier: Modifier = Modifier) {
  Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
    repeat(total) { index ->
      Box(
        modifier = Modifier
          .weight(1f)
          .height(6.dp)
          .background(
            color = if (index < current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(3.dp),
          ),
      )
    }
  }
}

/** "1,240 tokens · $0.0009" plus one bar per request (its input tokens); each new bar grows in on the right. */
@Composable
private fun TokenMeter(requestTokens: List<Int>, totalTokens: Int, costUsd: Double, modifier: Modifier = Modifier) {
  val maxTokens = (requestTokens.maxOrNull() ?: 1).coerceAtLeast(1)
  val inPreview = LocalInspectionMode.current
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    Text(
      formatTokens(totalTokens, costUsd),
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(
      modifier = Modifier.height(14.dp),
      verticalAlignment = Alignment.Bottom,
      horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
      requestTokens.forEachIndexed { index, tokens ->
        key(index) {
          val target = tokens.toFloat() / maxTokens
          val height = remember { Animatable(if (inPreview) target else 0f) }
          LaunchedEffect(target) { height.animateTo(target, tween(500, easing = FastOutSlowInEasing)) }
          Box(
            modifier = Modifier
              .width(5.dp)
              .fillMaxHeight(height.value.coerceIn(0.08f, 1f))
              .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(2.dp)),
          )
        }
      }
    }
  }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
  val shape = RoundedCornerShape(16.dp)
  when (message.speaker) {
    Speaker.Interviewer -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
      OutlinedCard(
        shape = shape,
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.widthIn(max = 300.dp),
      ) {
        Text(message.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(14.dp))
      }
    }
    Speaker.Candidate -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
      Card(
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = answerGreen(), contentColor = Color.White),
        modifier = Modifier.widthIn(max = 300.dp),
      ) {
        Text(message.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(14.dp))
      }
    }
  }
}

/** Interviewer card with three bouncing dots while the reply is on its way. */
@Composable
private fun TypingBubble() {
  val transition = rememberInfiniteTransition(label = "typing")
  Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
    OutlinedCard(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        repeat(3) { index ->
          val phase by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
              animation = tween(400, easing = FastOutSlowInEasing),
              repeatMode = RepeatMode.Reverse,
              initialStartOffset = StartOffset(index * 140),
            ),
            label = "dot$index",
          )
          Box(
            modifier = Modifier
              .offset(y = (-4 * phase).dp)
              .alpha(0.35f + 0.65f * phase)
              .size(8.dp)
              .background(MaterialTheme.colorScheme.onSurfaceVariant, RoundedCornerShape(50)),
          )
        }
      }
    }
  }
}

@Composable
private fun ErrorRow(message: String, onRetry: () -> Unit) {
  Surface(
    color = MaterialTheme.colorScheme.errorContainer,
    contentColor = MaterialTheme.colorScheme.onErrorContainer,
    shape = MaterialTheme.shapes.medium,
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 20.dp),
  ) {
    Row(
      modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(message, style = MaterialTheme.typography.bodyMedium, maxLines = 3, modifier = Modifier.weight(1f))
      TextButton(onClick = onRetry) { Text("Retry") }
    }
  }
}

@Composable
private fun AnswerBar(
  draft: String,
  canSend: Boolean,
  onDraftChange: (String) -> Unit,
  onSend: () -> Unit,
) {
  Surface(color = MaterialTheme.colorScheme.background) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
      verticalAlignment = Alignment.Bottom,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      OutlinedTextField(
        value = draft,
        onValueChange = onDraftChange,
        placeholder = { Text("Type your answer…") },
        minLines = 2,
        maxLines = 6,
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors(),
        modifier = Modifier.weight(1f),
      )
      Button(
        onClick = onSend,
        enabled = canSend,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.height(56.dp),
      ) {
        Text("Send")
      }
    }
  }
}

// ---------------------------------------------------------------------------------------------
// Screen 3: Scorecard
// ---------------------------------------------------------------------------------------------

@Composable
private fun ScorecardStep(
  state: MockInterviewUiState,
  onShare: (ImageBitmap) -> Unit,
  onNewInterview: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val full = state.fullMemory ?: return
  val lastThree = state.lastThreeTurns ?: return
  val inPreview = LocalInspectionMode.current
  val graphicsLayer = rememberGraphicsLayer()
  val scope = rememberCoroutineScope()
  // Share waits for the count-up, so the image shows the final number.
  var countUpDone by remember(full) { mutableStateOf(inPreview || full.parsed == null) }

  Column(modifier = modifier.padding(bottom = 16.dp)) {
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState()),
    ) {
      // Only this column goes into the shared image: record it, then draw it as usual.
      Column(
        modifier = Modifier
          .drawWithContent {
            graphicsLayer.record { this@drawWithContent.drawContent() }
            drawLayer(graphicsLayer)
          }
          .background(MaterialTheme.colorScheme.background)
          .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
          SectionLabel(listOfNotNull(state.selectedTopic?.label, state.selectedLevel?.label).joinToString(" · "))
          val parsed = full.parsed
          if (parsed != null) {
            CountUpScore(score = parsed.score, onFinished = { countUpDone = true })
          } else {
            BigScore(text = "–")
          }
        }

        val parsed = full.parsed
        if (parsed != null) {
          NoteCard("Strongest answer", parsed.strongest, accent = answerGreen())
          NoteCard("Weakest answer", parsed.weakest, accent = MaterialTheme.colorScheme.error)
          NoteCard("Study next", parsed.studyNext, accent = MaterialTheme.colorScheme.primary)
        } else {
          NoteCard("Interviewer's reply", full.reply, accent = MaterialTheme.colorScheme.outline)
        }

        MemoryComparison(full = full, lastThree = lastThree)

        Text(
          SHARE_FOOTER,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
          modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        )
      }
    }

    Row(
      modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      OutlinedButton(
        onClick = { scope.launch { onShare(graphicsLayer.toImageBitmap()) } },
        enabled = countUpDone,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
          .weight(1f)
          .height(52.dp),
      ) { Text("Share") }
      Button(
        onClick = onNewInterview,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
          .weight(1f)
          .height(52.dp),
      ) { Text("New interview") }
    }
  }
}

/** Big "7/10" that counts up from 0 the first time it shows. */
@Composable
private fun CountUpScore(score: Int, onFinished: () -> Unit) {
  val inPreview = LocalInspectionMode.current
  val shown = remember(score) { Animatable(if (inPreview) score.toFloat() else 0f) }
  LaunchedEffect(score) {
    shown.animateTo(score.toFloat(), tween(1_200, easing = FastOutSlowInEasing))
    onFinished()
  }
  BigScore(text = shown.value.roundToInt().toString())
}

@Composable
private fun BigScore(text: String) {
  Text(
    buildAnnotatedString {
      append(text)
      withStyle(SpanStyle(fontSize = 40.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)) { append("/10") }
    },
    fontSize = 112.sp,
    fontWeight = FontWeight.Bold,
    lineHeight = 120.sp,
    color = MaterialTheme.colorScheme.primary,
  )
}

@Composable
private fun NoteCard(label: String, text: String, accent: Color) {
  OutlinedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
      Box(
        modifier = Modifier
          .padding(top = 4.dp)
          .size(10.dp)
          .background(accent, RoundedCornerShape(50)),
      )
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionLabel(label)
        Text(text, style = MaterialTheme.typography.bodyLarge)
      }
    }
  }
}

@Composable
private fun MemoryComparison(full: MemoryResult, lastThree: MemoryResult) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 8.dp)) {
    SectionLabel("Same last answer, two kinds of memory")
    Row(
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.height(IntrinsicSize.Min),
    ) {
      MemoryColumn("Full memory", full, Modifier.weight(1f).fillMaxHeight())
      MemoryColumn("Last 3 turns", lastThree, Modifier.weight(1f).fillMaxHeight())
    }
    if (full.inputTokens > 0) {
      val saved = ((1f - lastThree.inputTokens.toFloat() / full.inputTokens) * 100).roundToInt()
      val fullScore = full.parsed?.score
      val shortScore = lastThree.parsed?.score
      val scoreNote = when {
        fullScore == null || shortScore == null -> "."
        fullScore == shortScore -> " for the same score."
        shortScore < fullScore -> " and scored ${fullScore - shortScore} lower."
        else -> " and scored ${shortScore - fullScore} higher."
      }
      Text(
        "Last 3 turns sent $saved% fewer input tokens$scoreNote",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun MemoryColumn(title: String, result: MemoryResult, modifier: Modifier = Modifier) {
  OutlinedCard(
    shape = MaterialTheme.shapes.large,
    colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      SectionLabel(title)
      Text(
        result.parsed?.let { "${it.score}/10" } ?: "–/10",
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
      )
      Text(
        String.format(Locale.US, "%,d input tokens", result.inputTokens),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      val parsed = result.parsed
      val details = if (parsed != null) {
        "Strongest: ${parsed.strongest}\nWeakest: ${parsed.weakest}\nStudy next: ${parsed.studyNext}"
      } else {
        result.reply
      }
      Text(details, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 4.dp))
    }
  }
}

// ---------------------------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------------------------

@Composable
private fun answerGreen(): Color =
  if (MaterialTheme.colorScheme.background.luminance() < 0.5f) AnswerGreenDark else AnswerGreenLight

private fun formatTokens(tokens: Int, costUsd: Double): String =
  String.format(Locale.US, "%,d tokens · $%.4f", tokens, costUsd)
