package com.example.emptyandroidproject.ui.compare

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.emptyandroidproject.data.GeminiModel
import java.util.Locale
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CompareUiState(
  val english: String = "Learning a new language opens doors to new cultures.",
  val urdu: String = "نئی زبان سیکھنا نئی ثقافتوں کے دروازے کھولتا ہے۔",
  val englishTokens: Int? = null,
  val urduTokens: Int? = null,
  val isLoading: Boolean = false,
  val error: String? = null,
) {
  val canCount: Boolean get() = !isLoading && english.isNotBlank() && urdu.isNotBlank()
  val verdict: TokenVerdict? get() =
    if (englishTokens != null && urduTokens != null) TokenVerdict.of(englishTokens, urduTokens) else null
}

/** Which sentence uses more tokens, and by how much. */
data class TokenVerdict(val headline: String, val detail: String) {
  companion object {
    fun of(english: Int, urdu: Int): TokenVerdict {
      if (english == urdu) {
        return TokenVerdict("Both use $english tokens", "Same count for the same meaning")
      }
      val urduMore = urdu > english
      val moreLang = if (urduMore) "Urdu" else "English"
      val fewerLang = if (urduMore) "English" else "Urdu"
      val more = maxOf(english, urdu)
      val fewer = minOf(english, urdu)
      val difference = more - fewer
      val noun = if (difference == 1) "token" else "tokens"
      val detail = if (fewer > 0) {
        "${formatRatio(more.toDouble() / fewer)}× the $fewerLang count for the same meaning"
      } else {
        "$fewerLang used no tokens"
      }
      return TokenVerdict("$moreLang uses $difference more $noun", detail)
    }

    /** 2.0 -> "2", 2.67 -> "2.7" */
    fun formatRatio(ratio: Double): String {
      val rounded = String.format(Locale.US, "%.1f", ratio)
      return rounded.removeSuffix(".0")
    }
  }
}

class CompareViewModel : ViewModel() {
  private val model = GeminiModel.model

  private val _uiState = MutableStateFlow(CompareUiState())
  val uiState: StateFlow<CompareUiState> = _uiState.asStateFlow()

  fun onEnglishChange(text: String) {
    _uiState.update { it.copy(english = text, englishTokens = null, urduTokens = null) }
  }

  fun onUrduChange(text: String) {
    _uiState.update { it.copy(urdu = text, englishTokens = null, urduTokens = null) }
  }

  /** Counts tokens for both sentences at the same time. */
  fun count() {
    val state = _uiState.value
    if (!state.canCount) return
    _uiState.update { it.copy(isLoading = true, error = null) }

    viewModelScope.launch {
      try {
        val english = async { model.countTokens(state.english.trim()).totalTokens }
        val urdu = async { model.countTokens(state.urdu.trim()).totalTokens }
        _uiState.update {
          it.copy(englishTokens = english.await(), urduTokens = urdu.await(), isLoading = false)
        }
      } catch (e: Exception) {
        _uiState.update { it.copy(isLoading = false, error = e.message ?: "Request failed") }
      }
    }
  }
}
