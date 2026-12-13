package com.example.emptyandroidproject.ui.sampling

import kotlin.math.exp
import kotlin.random.Random

/** A tiny, offline stand-in for how a model chooses its next word. */
object Sampler {
  /** Raw scores (logits) for the word after "The best thing about Android is that it's ___". */
  val scores: Map<String, Double> = linkedMapOf(
    "flexible" to 3.0,
    "open" to 2.4,
    "fun" to 1.9,
    "powerful" to 1.5,
    "everywhere" to 1.1,
    "free" to 0.7,
  )

  /** Softmax of `score / temperature`, highest first. Values add up to 1. */
  fun probabilities(scores: Map<String, Double>, temperature: Double): Map<String, Double> {
    require(temperature > 0) { "temperature must be > 0" }
    if (scores.isEmpty()) return emptyMap()
    val max = scores.values.max()
    // Subtract the max so exp() never overflows at low temperatures.
    val weights = scores.mapValues { (_, s) -> exp((s - max) / temperature) }
    val total = weights.values.sum()
    return weights.entries
      .sortedByDescending { it.value }
      .associateTo(LinkedHashMap()) { it.key to it.value / total }
  }

  /**
   * Keeps the [topK] most likely words, then the smallest prefix of those whose cumulative
   * probability reaches [topP] (always at least one word), renormalized to add up to 1.
   */
  fun shortlist(words: Map<String, Double>, topK: Int, topP: Double): Map<String, Double> {
    val sorted = words.entries.sortedByDescending { it.value }.take(topK.coerceAtLeast(1))
    val kept = ArrayList<Map.Entry<String, Double>>()
    var cumulative = 0.0
    for (entry in sorted) {
      kept += entry
      cumulative += entry.value
      if (cumulative >= topP - 1e-9) break
    }
    val total = kept.sumOf { it.value }
    return kept.associateTo(LinkedHashMap()) { it.key to it.value / total }
  }

  /** Draws one word, weighted by its probability. */
  fun pick(words: Map<String, Double>, random: Random = Random.Default): String {
    require(words.isNotEmpty()) { "nothing to pick from" }
    var r = random.nextDouble() * words.values.sum()
    for ((word, p) in words) {
      r -= p
      if (r < 0) return word
    }
    return words.keys.last()
  }
}
