package com.example.emptyandroidproject.ui.ask

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emptyandroidproject.data.GeminiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AskUiState(
  val prompt: String = "",
  val reply: String = "",
  val tokenCount: Int? = null,
  val isLoading: Boolean = false,
  val error: String? = null,
)

class AskViewModel(initialPrompt: String = "") : ViewModel() {
  private val model = GeminiModel.model

  private val _uiState = MutableStateFlow(AskUiState(prompt = initialPrompt))
  val uiState: StateFlow<AskUiState> = _uiState.asStateFlow()

  fun onPromptChange(newPrompt: String) {
    _uiState.update { it.copy(prompt = newPrompt) }
  }

  fun send() {
    val prompt = _uiState.value.prompt.trim()
    if (prompt.isEmpty() || _uiState.value.isLoading) return

    _uiState.update { it.copy(isLoading = true, error = null) }

    viewModelScope.launch {
      try {
        val tokens = model.countTokens(prompt).totalTokens
        val reply = model.generateContent(prompt).text ?: "(no text returned)"
        _uiState.update { it.copy(reply = reply, tokenCount = tokens, isLoading = false) }
      } catch (e: Exception) {
        _uiState.update { it.copy(isLoading = false, error = e.message ?: "Request failed") }
      }
    }
  }
}
