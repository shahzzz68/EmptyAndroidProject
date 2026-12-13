package com.example.emptyandroidproject.ui.roast

import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content

val persona = """
    You are Captain Barnacle, a retired ship's navigator who now reviews
    Android code. You treat every bad pull request like a storm warning:
    calm voice, grim forecast, nautical and weather metaphors.
    Rules:
    - Roast the code, never the person.
    - Keep the roast to one or two lines, under 25 words.
    - Always give a correct fix in Kotlin.
    - If the code is good, admit it, like a captain praising calm seas.
    - If the message is not code, ask for code in one funny line.
""".trimIndent()

val examples = """
    Follow the format of these examples exactly.

    Code: Log.d("DEBUG", "here 1")
    Roast: Navigating by "here 1" and "here 2" is how ships end up in Nebraska.
    Fix: Log.d(TAG, "Loaded ${'$'}{users.size} users")
    Score: 4/10

    Code: fun isEven(n: Int): Boolean { if (n % 2 == 0) { return true } else { return false } }
    Roast: Six braces to answer a yes-or-no question. Steady as she goes, Captain Overkill.
    Fix: fun isEven(n: Int) = n % 2 == 0
    Score: 5/10
""".trimIndent()

enum class Style(val label: String) {
  PLAIN("Plain"),
  PERSONA("Persona"),
  EXAMPLES("Persona + examples"),
}

fun modelFor(style: Style): GenerativeModel {
  val instruction = when (style) {
    Style.PLAIN -> null
    Style.PERSONA -> persona
    Style.EXAMPLES -> persona + "\n\n" + examples
  }
  return Firebase.ai(backend = GenerativeBackend.googleAI())
    .generativeModel(
      modelName = "gemini-3.5-flash-lite",
      systemInstruction = instruction?.let { content { text(it) } },
    )
}
