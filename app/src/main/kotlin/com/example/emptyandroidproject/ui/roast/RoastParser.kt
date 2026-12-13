package com.example.emptyandroidproject.ui.roast

/** The three labelled parts of a reply. A part is null when the model did not write it. */
data class RoastResult(val roast: String?, val fix: String?, val score: Int?) {
  /** True when no label was found, so the caller should show the plain reply. */
  val isEmpty: Boolean get() = roast == null && fix == null
}

private val labelRegex = Regex("""^[*_`#>\s-]*(Roast|Fix|Score)[*_`]*\s*:[*_`]*\s*(.*)$""", RegexOption.IGNORE_CASE)

private enum class Section { NONE, ROAST, FIX }

/**
 * Reads the lines that start with "Roast:", "Fix:" and "Score:". The Roast and the Fix may span
 * several lines; they run until the next label. Never throws.
 */
fun parseRoast(reply: String): RoastResult {
  val roast = StringBuilder()
  val fix = StringBuilder()
  var score: Int? = null
  var section = Section.NONE

  for (line in reply.lines()) {
    val match = labelRegex.matchEntire(line)
    if (match != null) {
      val text = match.groupValues[2]
      when (match.groupValues[1].lowercase()) {
        "roast" -> { section = Section.ROAST; roast.appendLine(text) }
        "fix" -> { section = Section.FIX; fix.appendLine(text) }
        else -> {
          section = Section.NONE
          score = Regex("""\d+""").find(text)?.value?.toIntOrNull()?.coerceIn(0, 10)
        }
      }
    } else {
      when (section) {
        Section.ROAST -> roast.appendLine(line)
        Section.FIX -> fix.appendLine(line)
        Section.NONE -> Unit
      }
    }
  }

  return RoastResult(
    roast = roast.toString().trim().ifEmpty { null },
    fix = stripFences(fix.toString()).ifEmpty { null },
    score = score,
  )
}

/** Drops ``` fence lines the model may wrap the fix in. */
private fun stripFences(text: String): String =
  text.lines().filterNot { it.trim().startsWith("```") }.joinToString("\n").trim()
