package com.example.emptyandroidproject.ui.roast

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RoastUiState(
  val code: String = "",
  val style: Style = Style.EXAMPLES,
  /** The code that was actually roasted; the card shows this, not what is typed now. */
  val roastedCode: String = "",
  val reply: String = "",
  val isStreaming: Boolean = false,
  val error: String? = null,
)

class RoastViewModel : ViewModel() {
  // One model per style, created once and reused for every roast.
  private val models = Style.entries.associateWith(::modelFor)
  private var streamJob: Job? = null

  private val _uiState = MutableStateFlow(RoastUiState())
  val uiState: StateFlow<RoastUiState> = _uiState.asStateFlow()

  fun onCodeChange(code: String) = _uiState.update { it.copy(code = code) }

  fun onStyleChange(style: Style) = _uiState.update { it.copy(style = style) }

  fun roast() {
    val state = _uiState.value
    val code = state.code.trim()
    if (code.isEmpty() || state.isStreaming) return
    val model = models.getValue(state.style)

    _uiState.update { it.copy(roastedCode = code, reply = "", error = null, isStreaming = true) }
    streamJob = viewModelScope.launch {
      try {
        model.generateContentStream("Code: $code").collect { chunk ->
          val text = chunk.text
          if (!text.isNullOrEmpty()) _uiState.update { it.copy(reply = it.reply + text) }
        }
        _uiState.update { it.copy(reply = it.reply.ifBlank { "(no text returned)" }, isStreaming = false) }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isStreaming = false) }
        throw e
      } catch (e: Exception) {
        _uiState.update { it.copy(isStreaming = false, reply = "", error = e.message ?: "Request failed") }
      }
    }
  }
}
