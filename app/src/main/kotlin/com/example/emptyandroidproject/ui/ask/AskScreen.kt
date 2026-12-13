package com.example.emptyandroidproject.ui.ask

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyandroidproject.R
import com.example.emptyandroidproject.ui.components.AppTopBar
import com.example.emptyandroidproject.ui.components.MarkdownText
import com.example.emptyandroidproject.ui.components.SectionLabel
import com.example.emptyandroidproject.ui.components.SkeletonLine
import com.example.emptyandroidproject.ui.compare.CompareContent

private enum class AskMode(val label: String) { Ask("Ask"), Compare("Compare tokens") }

@Composable
fun AskScreen(
  initialPrompt: String,
  onBack: () -> Unit,
  viewModel: AskViewModel = viewModel { AskViewModel(initialPrompt) },
) {
  var mode by rememberSaveable { mutableStateOf(AskMode.Ask) }

  Scaffold(
    topBar = { AppTopBar(title = { Text("Ask Gemini") }, onBack = onBack) },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      ModeSwitch(selected = mode, onSelect = { mode = it })
      when (mode) {
        AskMode.Ask -> AskContent(viewModel)
        AskMode.Compare -> CompareContent()
      }
    }
  }
}

/** Two-option pill switch: Ask | Compare tokens. */
@Composable
private fun ModeSwitch(selected: AskMode, onSelect: (AskMode) -> Unit) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
      .padding(4.dp),
    horizontalArrangement = Arrangement.spacedBy(4.dp),
  ) {
    AskMode.entries.forEach { option ->
      val isSelected = option == selected
      Surface(
        onClick = { onSelect(option) },
        modifier = Modifier
          .weight(1f)
          .height(40.dp)
          .semantics {
            role = Role.Tab
            this.selected = isSelected
          },
        shape = MaterialTheme.shapes.small,
        color = if (isSelected) MaterialTheme.colorScheme.surfaceContainerLowest else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (isSelected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
      ) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
          Text(
            option.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
          )
        }
      }
    }
  }
}

/** Prompt TextField, Send button, and the reply with its token count. */
@Composable
private fun AskContent(viewModel: AskViewModel) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    SectionLabel("Prompt")
    OutlinedTextField(
      value = state.prompt,
      onValueChange = viewModel::onPromptChange,
      placeholder = { Text("Ask Gemini anything…") },
      minLines = 3,
      maxLines = 6,
      shape = MaterialTheme.shapes.large,
      textStyle = MaterialTheme.typography.bodyLarge,
      trailingIcon = {
        if (state.prompt.isNotEmpty()) {
          IconButton(onClick = { viewModel.onPromptChange("") }) {
            Icon(painterResource(R.drawable.ic_close), contentDescription = "Clear prompt", modifier = Modifier.size(18.dp))
          }
        }
      },
      colors = fieldColors(),
      modifier = Modifier.fillMaxWidth(),
    )
    PrimaryButton(
      text = if (state.isStreaming) "Streaming…" else "Send",
      icon = R.drawable.ic_send,
      loading = state.isStreaming,
      enabled = !state.isStreaming && state.prompt.isNotBlank(),
      onClick = viewModel::send,
      modifier = Modifier.padding(top = 4.dp),
    )
    if (state.isStreaming) {
      OutlinedButton(
        onClick = viewModel::cancel,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
          .fillMaxWidth()
          .height(48.dp),
      ) {
        Icon(painterResource(R.drawable.ic_close), contentDescription = null, modifier = Modifier.size(18.dp))
        Text("Stop", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 8.dp))
      }
    }
  }

  when {
    state.error != null -> ErrorCard(
      title = "Couldn't get a reply",
      message = "Check your connection and send again. Your prompt is kept.\n${state.error}",
      onRetry = viewModel::send,
    )
    state.isStreaming && state.reply.isEmpty() -> ReplyLoading()
    state.reply.isNotEmpty() -> ReplySection(
      reply = state.reply,
      tokenCount = state.tokenCount,
      stats = timingText(state),
    )
  }
}

/** "TTFT: X ms · Total: Y s", with "…" for values not known yet. */
private fun timingText(state: AskUiState): String {
  val ttft = state.ttftMs?.let { "$it ms" } ?: "…"
  val total = state.totalMs?.let { "%.1f s".format(it / 1000.0) } ?: "…"
  val stopped = if (state.wasCancelled) " · Stopped" else ""
  return "TTFT: $ttft · Total: $total$stopped"
}

@Composable
private fun ReplySection(reply: String, tokenCount: Int?, stats: String) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SectionLabel("Reply")
      TokenChip(tokenCount)
    }
    Card {
      MarkdownText(
        markdown = reply,
        modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
      )
    }
    Text(
      text = stats,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun TokenChip(tokenCount: Int?) {
  Row(
    modifier = Modifier
      .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(50))
      .padding(horizontal = 10.dp, vertical = 5.dp),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      painterResource(R.drawable.ic_tokens),
      contentDescription = null,
      tint = MaterialTheme.colorScheme.onPrimaryContainer,
      modifier = Modifier.size(12.dp),
    )
    Text(
      text = "${tokenCount ?: "?"} tokens in prompt",
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onPrimaryContainer,
    )
  }
}

@Composable
private fun ReplyLoading() {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SectionLabel("Reply")
      SkeletonLine(fraction = 0.3f, height = 24.dp)
    }
    Card {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SkeletonLine(1f)
        SkeletonLine(0.9f)
        SkeletonLine(0.62f)
      }
    }
  }
}

// --- Pieces shared with the Compare tokens screen ---------------------------------------------

@Composable
internal fun Card(content: @Composable () -> Unit) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.surfaceContainerLowest,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    content = content,
  )
}

@Composable
internal fun fieldColors() = OutlinedTextFieldDefaults.colors(
  focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
  focusedBorderColor = MaterialTheme.colorScheme.primary,
  unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
)

@Composable
internal fun PrimaryButton(
  text: String,
  icon: Int,
  loading: Boolean,
  enabled: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Button(
    onClick = onClick,
    enabled = enabled,
    shape = MaterialTheme.shapes.medium,
    colors = ButtonDefaults.buttonColors(
      disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
      disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ),
    modifier = modifier
      .fillMaxWidth()
      .height(52.dp),
  ) {
    if (loading) {
      CircularProgressIndicator(
        strokeWidth = 2.dp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
    }
    Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 10.dp))
    if (!loading) Icon(painterResource(icon), contentDescription = null, modifier = Modifier.size(18.dp))
  }
}

@Composable
internal fun ErrorCard(title: String, message: String, onRetry: () -> Unit) {
  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = MaterialTheme.colorScheme.errorContainer,
    contentColor = MaterialTheme.colorScheme.onErrorContainer,
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
      Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(painterResource(R.drawable.ic_alert), contentDescription = null, tint = MaterialTheme.colorScheme.error)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
          Text(message, style = MaterialTheme.typography.bodyMedium)
        }
      }
      Button(
        onClick = onRetry,
        shape = MaterialTheme.shapes.small,
        colors = ButtonDefaults.buttonColors(
          containerColor = MaterialTheme.colorScheme.error,
          contentColor = MaterialTheme.colorScheme.onError,
        ),
        modifier = Modifier.height(44.dp),
      ) { Text("Try again") }
    }
  }
}
