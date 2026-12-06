package com.example.emptyandroidproject.ui.compare

import org.junit.Assert.assertEquals
import org.junit.Test

class TokenVerdictTest {

  @Test
  fun urduUsesMore() {
    val verdict = TokenVerdict.of(english = 9, urdu = 18)
    assertEquals("Urdu uses 9 more tokens", verdict.headline)
    assertEquals("2× the English count for the same meaning", verdict.detail)
  }

  @Test
  fun englishUsesMore_singularToken() {
    val verdict = TokenVerdict.of(english = 4, urdu = 3)
    assertEquals("English uses 1 more token", verdict.headline)
    assertEquals("1.3× the Urdu count for the same meaning", verdict.detail)
  }

  @Test
  fun equalCounts() {
    assertEquals("Both use 7 tokens", TokenVerdict.of(7, 7).headline)
  }

  @Test
  fun formatRatio_dropsTrailingZero() {
    assertEquals("2", TokenVerdict.formatRatio(2.0))
    assertEquals("2.7", TokenVerdict.formatRatio(2.666))
  }
}
