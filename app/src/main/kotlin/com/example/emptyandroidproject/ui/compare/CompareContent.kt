package com.example.emptyandroidproject.ui.compare

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyandroidproject.R
import com.example.emptyandroidproject.ui.ask.Card
import com.example.emptyandroidproject.ui.ask.ErrorCard
import com.example.emptyandroidproject.ui.ask.PrimaryButton
import com.example.emptyandroidproject.ui.ask.fieldColors
import com.example.emptyandroidproject.ui.components.SectionLabel
import com.example.emptyandroidproject.ui.components.SkeletonLine

/** Counts tokens for the same sentence in English and Urdu and says which uses more. */
@Composable
fun CompareContent(viewModel: CompareViewModel = viewModel { CompareViewModel() }) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    SectionLabel("English")
    OutlinedTextField(
      value = state.english,
      onValueChange = viewModel::onEnglishChange,
      minLines = 2,
      maxLines = 4,
      shape = MaterialTheme.shapes.medium,
      textStyle = MaterialTheme.typography.bodyLarge,
      colors = fieldColors(),
      modifier = Modifier.fillMaxWidth(),
    )
  }

  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    SectionLabel("Urdu · same sentence")
    OutlinedTextField(
      value = state.urdu,
      onValueChange = viewModel::onUrduChange,
      minLines = 2,
      maxLines = 4,
      shape = MaterialTheme.shapes.medium,
      textStyle = MaterialTheme.typography.bodyLarge.copy(
        fontSize = MaterialTheme.typography.bodyLarge.fontSize * 1.1f,
        lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.4f,
        textDirection = TextDirection.Rtl,
        localeList = LocaleList("ur"),
      ),
      colors = fieldColors(),
      modifier = Modifier.fillMaxWidth(),
    )
  }

  PrimaryButton(
    text = if (state.isLoading) "Counting…" else "Count tokens",
    icon = R.drawable.ic_tokens,
    loading = state.isLoading,
    enabled = state.canCount,
    onClick = viewModel::count,
  )

  val verdict = state.verdict
  when {
    state.error != null -> ErrorCard(
      title = "Couldn't count tokens",
      message = "Check your connection and try again.\n${state.error}",
      onRetry = viewModel::count,
    )
    state.isLoading -> Card {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SkeletonLine(0.7f, height = 20.dp)
        SkeletonLine(1f)
        SkeletonLine(1f)
      }
    }
    verdict != null -> ResultCard(
      verdict = verdict,
      englishTokens = state.englishTokens ?: 0,
      urduTokens = state.urduTokens ?: 0,
    )
  }
}

@Composable
private fun ResultCard(verdict: TokenVerdict, englishTokens: Int, urduTokens: Int) {
  val max = maxOf(englishTokens, urduTokens, 1)
  Card {
    Column(
      modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(verdict.headline, style = MaterialTheme.typography.headlineSmall)
        Text(
          verdict.detail,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TokenBar("English", englishTokens, englishTokens.toFloat() / max, MaterialTheme.colorScheme.secondary)
        TokenBar("Urdu", urduTokens, urduTokens.toFloat() / max, MaterialTheme.colorScheme.primary)
      }
    }
  }
}

@Composable
private fun TokenBar(label: String, tokens: Int, fraction: Float, color: Color) {
  Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      label,
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      modifier = Modifier.width(56.dp),
    )
    Box(
      modifier = Modifier
        .weight(1f)
        .height(12.dp)
        .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(6.dp)),
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth(fraction.coerceIn(0f, 1f))
          .height(12.dp)
          .background(color, RoundedCornerShape(6.dp)),
      )
    }
    Text(
      tokens.toString(),
      style = MaterialTheme.typography.bodyMedium,
      fontWeight = FontWeight.SemiBold,
      textAlign = TextAlign.End,
      modifier = Modifier.width(32.dp),
    )
  }
}
