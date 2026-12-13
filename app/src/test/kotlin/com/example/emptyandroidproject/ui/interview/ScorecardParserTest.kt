package com.example.emptyandroidproject.ui.interview

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScorecardParserTest {
  @Test
  fun parsesAllFourLines() {
    val p = parseScorecard(
      "Score: 7/10\nStrongest: Answer 2, clear example.\nWeakest: Answer 4, vague.\nStudy next: derivedStateOf",
    )!!
    assertEquals(7, p.score)
    assertEquals("Answer 2, clear example.", p.strongest)
    assertEquals("Answer 4, vague.", p.weakest)
    assertEquals("derivedStateOf", p.studyNext)
  }

  @Test
  fun handlesBoldLabelsBulletsSpacesAndCase() {
    val p = parseScorecard(
      "Here you go:\n- **Score:** 8 / 10\n* **strongest:** A1\n**Weakest:** A3\n**Study Next:** Testing",
    )!!
    assertEquals(8, p.score)
    assertEquals("A1", p.strongest)
    assertEquals("A3", p.weakest)
    assertEquals("Testing", p.studyNext)
  }

  @Test
  fun missingLineGivesNull() {
    assertNull(parseScorecard("Score: 6/10\nStrongest: A1\nWeakest: A2"))
  }

  @Test
  fun unreadableScoreGivesNull() {
    assertNull(parseScorecard("Score: pretty good\nStrongest: A1\nWeakest: A2\nStudy next: X"))
  }

  @Test
  fun plainQuestionGivesNull() {
    assertNull(parseScorecard("What does remember do?"))
  }
}
