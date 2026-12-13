package com.example.emptyandroidproject.ui.sampling

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Test

class SamplerTest {

  @Test
  fun probabilitiesAddUpToOne() {
    for (t in listOf(0.1, 0.7, 1.0, 2.0)) {
      val sum = Sampler.probabilities(Sampler.scores, t).values.sum()
      assertEquals("temperature $t", 1.0, sum, 1e-9)
    }
  }

  @Test
  fun shortlistAddsUpToOne() {
    val probs = Sampler.probabilities(Sampler.scores, 1.0)
    assertEquals(1.0, Sampler.shortlist(probs, 3, 0.8).values.sum(), 1e-9)
  }

  @Test
  fun topKOneAlwaysPicksFlexible() {
    val random = Random(42)
    for (t in listOf(0.1, 1.0, 2.0)) {
      for (p in listOf(0.1, 0.5, 1.0)) {
        val pool = Sampler.shortlist(Sampler.probabilities(Sampler.scores, t), topK = 1, topP = p)
        repeat(200) { assertEquals("flexible", Sampler.pick(pool, random)) }
      }
    }
  }

  @Test
  fun viewModelPick20WithTopKOneIsAllFlexible() {
    val vm = SamplingViewModel(Random(7))
    vm.setTemperature(2.0)
    vm.setTopK(1)
    vm.pick20()
    assertEquals(mapOf("flexible" to 20), vm.uiState.value.pickCounts)
  }
}
