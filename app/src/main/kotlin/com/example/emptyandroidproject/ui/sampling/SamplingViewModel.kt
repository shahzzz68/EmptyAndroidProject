package com.example.emptyandroidproject.ui.sampling

import androidx.lifecycle.ViewModel
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** One bar: the word's probability after temperature, and whether Top-K/Top-P kept it. */
data class WordRow(val word: String, val probability: Double, val kept: Boolean)

data class SamplingUiState(
  val temperature: Double = 1.0,
  val topK: Int = 6,
  val topP: Double = 1.0,
  val rows: List<WordRow> = emptyList(),
  /** How often each word came up in the last "Pick 20"; empty until then. */
  val pickCounts: Map<String, Int> = emptyMap(),
)

/** Local-only playground state: no AI model is called here. */
class SamplingViewModel(private val random: Random = Random.Default) : ViewModel() {
  private val _uiState = MutableStateFlow(withRows(SamplingUiState()))
  val uiState: StateFlow<SamplingUiState> = _uiState.asStateFlow()

  fun setTemperature(value: Double) = updateSettings { it.copy(temperature = value.coerceIn(0.1, 2.0)) }

  fun setTopK(value: Int) = updateSettings { it.copy(topK = value.coerceIn(1, 6)) }

  fun setTopP(value: Double) = updateSettings { it.copy(topP = value.coerceIn(0.1, 1.0)) }

  fun pick20() {
    _uiState.update { state ->
      val pool = shortlistFor(state)
      val counts = List(20) { Sampler.pick(pool, random) }.groupingBy { it }.eachCount()
      state.copy(pickCounts = counts)
    }
  }

  /** Old counts no longer match new settings, so they are cleared. */
  private fun updateSettings(change: (SamplingUiState) -> SamplingUiState) {
    _uiState.update { withRows(change(it)).copy(pickCounts = emptyMap()) }
  }

  private fun withRows(state: SamplingUiState): SamplingUiState {
    val probs = Sampler.probabilities(Sampler.scores, state.temperature)
    val kept = Sampler.shortlist(probs, state.topK, state.topP).keys
    return state.copy(rows = probs.map { (word, p) -> WordRow(word, p, word in kept) })
  }

  private fun shortlistFor(state: SamplingUiState): Map<String, Double> =
    Sampler.shortlist(Sampler.probabilities(Sampler.scores, state.temperature), state.topK, state.topP)
}
