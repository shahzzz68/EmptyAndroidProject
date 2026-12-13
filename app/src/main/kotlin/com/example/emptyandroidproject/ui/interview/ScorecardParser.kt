package com.example.emptyandroidproject.ui.interview

private val scoreRegex = Regex("""(\d+)\s*/\s*10""")

/**
 * Reads the "Score:", "Strongest:", "Weakest:" and "Study next:" lines of the final reply.
 * Returns null if any of them is missing, so the screen can show the plain reply instead.
 */
fun parseScorecard(reply: String): ParsedScore? {
  val lines = reply.lines().map { it.replace("**", "").replace("__", "").trim().trimStart('-', '*', ' ') }

  fun valueOf(label: String): String? = lines
    .firstOrNull { it.startsWith("$label:", ignoreCase = true) }
    ?.substring(label.length + 1)
    ?.trim()
    ?.takeIf { it.isNotEmpty() }

  val score = valueOf("Score")
    ?.let { scoreRegex.find(it)?.groupValues?.get(1)?.toIntOrNull() }
    ?.takeIf { it in 0..10 }
    ?: return null
  return ParsedScore(
    score = score,
    strongest = valueOf("Strongest") ?: return null,
    weakest = valueOf("Weakest") ?: return null,
    studyNext = valueOf("Study next") ?: return null,
  )
}
