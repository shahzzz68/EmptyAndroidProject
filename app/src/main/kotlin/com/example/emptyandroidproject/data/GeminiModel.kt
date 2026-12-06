package com.example.emptyandroidproject.data

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend

/** The Gemini model shared by the Ask and Compare tokens screens. */
object GeminiModel {
  const val NAME = "gemini-3.5-flash-lite"

  // The API key stays in Firebase; the app only talks to the model through the SDK.
  val model: GenerativeModel by lazy {
    Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(NAME)
  }
}
