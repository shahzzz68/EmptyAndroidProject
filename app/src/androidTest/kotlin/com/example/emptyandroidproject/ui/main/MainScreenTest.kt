package com.example.emptyandroidproject.ui.main

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** UI tests for [com.example.emptyandroidproject.ui.main.MainScreen]. */
class MainScreenTest {

  @get:Rule val composeTestRule = createAndroidComposeRule<ComponentActivity>()

  private var askedPrompt: String? = null

  @Before
  fun setup() {
    composeTestRule.setContent { MainScreen(onAsk = { askedPrompt = it }) }
  }

  @Test
  fun starterCard_opensAskWithItsPrompt() {
    composeTestRule.onNodeWithText("How does photosynthesis work?").performClick()
    assertEquals("How does photosynthesis work?", askedPrompt)
  }

  @Test
  fun askField_opensAskWithEmptyPrompt() {
    composeTestRule.onNodeWithText("Ask Gemini anything…").performClick()
    assertEquals("", askedPrompt)
  }
}
