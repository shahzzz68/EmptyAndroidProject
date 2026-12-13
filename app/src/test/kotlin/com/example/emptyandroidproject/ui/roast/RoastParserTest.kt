package com.example.emptyandroidproject.ui.roast

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoastParserTest {
  @Test
  fun parsesAllThreeParts() {
    val r = parseRoast("Roast: Too many !!.\nFix: val a = b ?: 0\nScore: 2/10")
    assertEquals("Too many !!.", r.roast)
    assertEquals("val a = b ?: 0", r.fix)
    assertEquals(2, r.score)
  }

  @Test
  fun fixCanSpanSeveralLines() {
    val r = parseRoast("Roast: Meh.\nFix: fun f() {\n  work()\n}\nScore: 6/10")
    assertEquals("fun f() {\n  work()\n}", r.fix)
    assertEquals(6, r.score)
  }

  @Test
  fun stripsCodeFencesAndBoldLabels() {
    val r = parseRoast("**Roast:** Ouch.\n**Fix:**\n```kotlin\nval x = 1\n```\n**Score:** 8/10")
    assertEquals("Ouch.", r.roast)
    assertEquals("val x = 1", r.fix)
    assertEquals(8, r.score)
  }

  @Test
  fun missingLabelsGiveEmptyResult() {
    val r = parseRoast("Hello! Send me some code, I am hungry.")
    assertTrue(r.isEmpty)
    assertNull(r.score)
  }

  @Test
  fun missingScoreIsNull() {
    val r = parseRoast("Roast: Fine.\nFix: val x = 1")
    assertEquals("Fine.", r.roast)
    assertNull(r.score)
  }

  @Test
  fun scoreIsClamped() {
    assertEquals(10, parseRoast("Roast: a\nScore: 12/10").score)
    assertEquals(10, parseRoast("Roast: a\nScore: 10/10").score)
  }

  @Test
  fun blankReplyDoesNotCrash() {
    assertTrue(parseRoast("").isEmpty)
  }

  @Test
  fun scoreColorBands() {
    assertEquals(scoreColor(0), scoreColor(4))
    assertEquals(scoreColor(5), scoreColor(7))
    assertEquals(scoreColor(8), scoreColor(10))
  }
}
