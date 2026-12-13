package com.example.emptyandroidproject.ui.sampling

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyandroidproject.ui.components.AppTopBar
import com.example.emptyandroidproject.ui.theme.EmptyAndroidProjectTheme
import java.util.Locale
import kotlin.math.roundToInt

/** Drag temperature / Top-K / Top-P and watch the next-word odds change. Runs fully offline. */
@Composable
fun SamplingScreen(
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: SamplingViewModel = viewModel { SamplingViewModel() },
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  SamplingContent(
    state = state,
    onBack = onBack,
    onTemperature = viewModel::setTemperature,
    onTopK = viewModel::setTopK,
    onTopP = viewModel::setTopP,
    onPick20 = viewModel::pick20,
    modifier = modifier,
  )
}

@Composable
private fun SamplingContent(
  state: SamplingUiState,
  onBack: () -> Unit,
  onTemperature: (Double) -> Unit,
  onTopK: (Int) -> Unit,
  onTopP: (Double) -> Unit,
  onPick20: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Scaffold(
    modifier = modifier,
    topBar = { AppTopBar(title = { Text("Sampling playground") }, onBack = onBack) },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
      Sentence()

      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        LabeledSlider(
          label = "Temperature",
          valueText = state.temperature.format(1),
          value = state.temperature.toFloat(),
          range = 0.1f..2.0f,
          onChange = { onTemperature(it.toDouble()) },
        )
        LabeledSlider(
          label = "Top-K",
          valueText = state.topK.toString(),
          value = state.topK.toFloat(),
          range = 1f..6f,
          steps = 4,
          onChange = { onTopK(it.roundToInt()) },
        )
        LabeledSlider(
          label = "Top-P",
          valueText = state.topP.format(2),
          value = state.topP.toFloat(),
          range = 0.1f..1.0f,
          onChange = { onTopP(it.toDouble()) },
        )
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        state.rows.forEach { row -> WordBar(row, count = state.pickCounts[row.word]) }
      }

      Button(onClick = onPick20, modifier = Modifier.fillMaxWidth()) { Text("Pick 20 words") }

      if (state.pickCounts.isNotEmpty()) {
        Text(
          "Picked from the shortlist 20 times. Counts are shown next to each word.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@Composable
private fun Sentence() {
  Text(
    buildAnnotatedString {
      // Non-breaking space keeps "it's" and the blank on the same line.
      append("The best thing about Android is that it's ")
      withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)) { append("___") }
    },
    style = MaterialTheme.typography.headlineSmall,
  )
}

@Composable
private fun LabeledSlider(
  label: String,
  valueText: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onChange: (Float) -> Unit,
  steps: Int = 0,
) {
  Column {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Text(label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
      Text(valueText, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
    }
    Slider(value = value, onValueChange = onChange, valueRange = range, steps = steps)
  }
}

/** Word, a bar as wide as its probability, the percentage, and (after Pick 20) its count. */
@Composable
private fun WordBar(row: WordRow, count: Int?) {
  val colors = MaterialTheme.colorScheme
  val textColor = if (row.kept) colors.onSurface else colors.onSurface.copy(alpha = 0.38f)
  val barColor = if (row.kept) colors.primary else colors.outlineVariant

  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(row.word, color = textColor, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(84.dp))
    Box(
      modifier = Modifier
        .weight(1f)
        .height(14.dp)
        .background(colors.surfaceContainerHigh, RoundedCornerShape(7.dp)),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(row.probability.toFloat().coerceIn(0f, 1f))
          .height(14.dp)
          .background(barColor, RoundedCornerShape(7.dp)),
      )
    }
    Text(
      "${(row.probability * 100).format(1)}%",
      color = textColor,
      style = MaterialTheme.typography.labelMedium,
      textAlign = TextAlign.End,
      modifier = Modifier.width(48.dp),
    )
    Text(
      if (count != null) "×$count" else "",
      color = colors.primary,
      style = MaterialTheme.typography.labelMedium,
      textAlign = TextAlign.End,
      modifier = Modifier.width(28.dp),
    )
  }
}

private fun Double.format(decimals: Int): String = String.format(Locale.US, "%.${decimals}f", this)

private val previewState = SamplingUiState(
  topK = 3,
  rows = Sampler.probabilities(Sampler.scores, 1.0).let { probs ->
    val kept = Sampler.shortlist(probs, 3, 1.0).keys
    probs.map { (w, p) -> WordRow(w, p, w in kept) }
  },
  pickCounts = mapOf("flexible" to 11, "open" to 6, "fun" to 3),
)

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun SamplingScreenPreview() {
  EmptyAndroidProjectTheme { SamplingContent(previewState, {}, {}, {}, {}, {}) }
}

@Preview(showBackground = true, showSystemUi = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SamplingScreenDarkPreview() {
  EmptyAndroidProjectTheme { SamplingContent(previewState, {}, {}, {}, {}, {}) }
}
