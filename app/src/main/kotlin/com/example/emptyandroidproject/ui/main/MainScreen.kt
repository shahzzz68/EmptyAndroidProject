package com.example.emptyandroidproject.ui.main

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.emptyandroidproject.R
import com.example.emptyandroidproject.data.GeminiModel
import com.example.emptyandroidproject.ui.components.AppTopBar
import com.example.emptyandroidproject.ui.components.IconTile
import com.example.emptyandroidproject.ui.theme.EmptyAndroidProjectTheme

private data class Starter(@DrawableRes val icon: Int, val prompt: String)

private val starters = listOf(
  Starter(R.drawable.ic_code, "Explain recursion with an example"),
  Starter(R.drawable.ic_leaf, "How does photosynthesis work?"),
  Starter(R.drawable.ic_monitor, "TCP vs UDP in plain words"),
  Starter(R.drawable.ic_calendar, "Plan a one-week study schedule"),
)

/** Home: headline, four starter questions, and an ask field at the bottom. */
@Composable
fun MainScreen(
  onAsk: (prompt: String) -> Unit,
  modifier: Modifier = Modifier,
  onOpenSampling: () -> Unit = {},
  onOpenRoast: () -> Unit = {},
  onOpenInterview: () -> Unit = {},
) {
  Scaffold(
    modifier = modifier,
    topBar = {
      AppTopBar(
        title = {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            IconTile(
              icon = R.drawable.ic_spark,
              size = 32.dp,
              container = MaterialTheme.colorScheme.primary,
              content = MaterialTheme.colorScheme.onPrimary,
            )
            Text("Gemini Learning", style = MaterialTheme.typography.titleMedium.copy(fontSize = MaterialTheme.typography.titleLarge.fontSize))
          }
        },
      )
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
    ) {
      Column(
        modifier = Modifier
          .weight(1f)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(24.dp),
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
          Text("What do you want to learn today?", style = MaterialTheme.typography.headlineMedium)
          Text(
            "Pick a starter or ask your own question below.",
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = MaterialTheme.typography.bodyLarge.fontSize),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        StarterGrid(onPick = onAsk)
        SamplingCard(onClick = onOpenSampling)
        RoastEntryCard(onClick = onOpenRoast)
        InterviewEntryCard(onClick = onOpenInterview)
      }

      Spacer(Modifier.size(16.dp))
      AskField(onClick = { onAsk("") })
      Text(
        text = "${GeminiModel.NAME} · Answers can be wrong.",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = Modifier
          .fillMaxWidth()
          .padding(top = 10.dp),
      )
    }
  }
}

@Composable
private fun StarterGrid(onPick: (String) -> Unit) {
  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    starters.chunked(2).forEach { row ->
      // Intrinsic height keeps both cards in a row the same height.
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.height(IntrinsicSize.Min)) {
        row.forEach { starter ->
          StarterCard(
            starter,
            onClick = { onPick(starter.prompt) },
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
          )
        }
      }
    }
  }
}

@Composable
private fun StarterCard(starter: Starter, onClick: () -> Unit, modifier: Modifier = Modifier) {
  Surface(
    onClick = onClick,
    modifier = modifier.heightIn(min = 132.dp),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      IconTile(icon = starter.icon)
      Text(starter.prompt, style = MaterialTheme.typography.bodyMedium.copy(fontSize = MaterialTheme.typography.bodyLarge.fontSize))
    }
  }
}

/** Opens the offline sampling playground. */
@Composable
private fun SamplingCard(onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      IconTile(icon = R.drawable.ic_tokens)
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Sampling playground", style = MaterialTheme.typography.titleSmall)
        Text(
          "See how temperature, Top-K and Top-P pick the next word.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

/** Opens the Roast My Code screen. */
@Composable
private fun RoastEntryCard(onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      IconTile(icon = R.drawable.ic_code)
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Roast my code", style = MaterialTheme.typography.titleSmall)
        Text(
          "Paste Kotlin, get a roast, a fix and a score to share.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

/** Opens the Mock Interviewer screen. */
@Composable
private fun InterviewEntryCard(onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(16.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      IconTile(icon = R.drawable.ic_monitor)
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("Mock Interviewer", style = MaterialTheme.typography.titleSmall)
        Text(
          "Five Android questions, then a scorecard.",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

/** Looks like a text field; opens the Ask screen. */
@Composable
private fun AskField(onClick: () -> Unit) {
  Surface(
    onClick = onClick,
    modifier = Modifier
      .fillMaxWidth()
      .heightIn(min = 60.dp),
    shape = RoundedCornerShape(24.dp),
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(start = 20.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        "Ask Gemini anything…",
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.weight(1f),
      )
      Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(44.dp)) {
        Icon(
          painterResource(R.drawable.ic_arrow_up),
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.padding(13.dp),
        )
      }
    }
  }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainScreenPreview() {
  EmptyAndroidProjectTheme { MainScreen(onAsk = {}) }
}

@Preview(showBackground = true, showSystemUi = true, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
fun MainScreenDarkPreview() {
  EmptyAndroidProjectTheme { MainScreen(onAsk = {}) }
}
