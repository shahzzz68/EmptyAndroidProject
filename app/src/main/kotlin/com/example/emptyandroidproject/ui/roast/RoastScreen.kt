package com.example.emptyandroidproject.ui.roast

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.emptyandroidproject.R
import com.example.emptyandroidproject.ui.ask.PrimaryButton
import com.example.emptyandroidproject.ui.ask.fieldColors
import com.example.emptyandroidproject.ui.components.AppTopBar
import com.example.emptyandroidproject.ui.components.SectionLabel
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch

@Composable
fun RoastScreen(onBack: () -> Unit, viewModel: RoastViewModel = viewModel { RoastViewModel() }) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val graphicsLayer = rememberGraphicsLayer()
  var sharing by remember { mutableStateOf(false) }
  var shareError by remember { mutableStateOf<String?>(null) }
  // Share waits until the score has finished counting up, so the image shows the final number.
  var countUpDone by remember(state.reply) { mutableStateOf(false) }

  Scaffold(topBar = { AppTopBar(title = { Text("Roast my code") }, onBack = onBack) }) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(start = 20.dp, end = 20.dp, bottom = 16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      SectionLabel("Your Kotlin code")
      OutlinedTextField(
        value = state.code,
        onValueChange = viewModel::onCodeChange,
        placeholder = { Text("Paste code here…", fontFamily = FontFamily.Monospace) },
        textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp),
        minLines = 6,
        maxLines = 12,
        shape = RoundedCornerShape(16.dp),
        colors = fieldColors(),
        modifier = Modifier.fillMaxWidth(),
      )

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
        Style.entries.forEach { style ->
          FilterChip(
            selected = state.style == style,
            onClick = { viewModel.onStyleChange(style) },
            enabled = !state.isStreaming,
            label = { Text(style.label) },
          )
        }
      }

      PrimaryButton(
        text = if (state.isStreaming) "Roasting…" else "Roast me",
        icon = R.drawable.ic_spark,
        loading = state.isStreaming,
        enabled = !state.isStreaming && state.code.isNotBlank(),
        onClick = viewModel::roast,
      )

      state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }

      if (state.isStreaming && state.reply.isNotEmpty()) {
        Text(state.reply, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }

      if (!state.isStreaming && state.reply.isNotEmpty()) {
        RoastCard(
          code = state.roastedCode,
          result = parseRoast(state.reply),
          plainReply = state.reply,
          onCountUpFinished = { countUpDone = true },
          // Record only the card into the layer, then draw it as usual.
          modifier = Modifier.drawWithContent {
            graphicsLayer.record { this@drawWithContent.drawContent() }
            drawLayer(graphicsLayer)
          },
        )
        PrimaryButton(
          text = if (sharing) "Sharing…" else "Share",
          icon = R.drawable.ic_send,
          loading = sharing,
          enabled = !sharing && countUpDone,
          onClick = {
            scope.launch {
              sharing = true
              shareError = null
              try {
                shareRoastImage(context, graphicsLayer.toImageBitmap().asAndroidBitmap())
              } catch (e: CancellationException) {
                throw e
              } catch (e: Exception) {
                shareError = e.message ?: "Couldn't share the image"
              } finally {
                sharing = false
              }
            }
          },
        )
        shareError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium) }
      }
    }
  }
}
