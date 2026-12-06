package com.example.emptyandroidproject.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

// A small Markdown renderer for Gemini replies. It covers what the model actually sends:
// headings, paragraphs, bullet and numbered lists, fenced code blocks, horizontal rules,
// and inline **bold**, *italic* / _italic_, and `code`. Anything else is shown as plain text.

/** One block of a Markdown document. */
sealed interface MdBlock {
  data class Heading(val level: Int, val text: String) : MdBlock
  data class Paragraph(val text: String) : MdBlock
  /** [marker] is "•" for bullets or "1." etc. for numbered items; [indent] is the nesting depth. */
  data class ListItem(val marker: String, val text: String, val indent: Int) : MdBlock
  data class Code(val code: String) : MdBlock
  data object Rule : MdBlock
}

private val headingRegex = Regex("""^(#{1,6})\s+(.*?)\s*#*\s*$""")
private val bulletRegex = Regex("""^(\s*)[-*+]\s+(.*)$""")
private val numberedRegex = Regex("""^(\s*)(\d+)[.)]\s+(.*)$""")
private val ruleRegex = Regex("""^\s*([-*_])(\s*\1){2,}\s*$""")

/** Splits Markdown text into blocks. */
fun parseMarkdown(markdown: String): List<MdBlock> {
  val blocks = mutableListOf<MdBlock>()
  val paragraph = StringBuilder()
  fun flushParagraph() {
    if (paragraph.isNotBlank()) blocks += MdBlock.Paragraph(paragraph.toString().trim())
    paragraph.clear()
  }

  val lines = markdown.replace("\r\n", "\n").lines()
  var i = 0
  while (i < lines.size) {
    val line = lines[i]
    val trimmed = line.trim()
    when {
      trimmed.startsWith("```") -> {
        flushParagraph()
        val code = StringBuilder()
        i++
        while (i < lines.size && !lines[i].trim().startsWith("```")) {
          if (code.isNotEmpty()) code.append('\n')
          code.append(lines[i])
          i++
        }
        blocks += MdBlock.Code(code.toString())
      }
      trimmed.isEmpty() -> flushParagraph()
      ruleRegex.matches(line) -> {
        flushParagraph()
        blocks += MdBlock.Rule
      }
      headingRegex.matches(trimmed) -> {
        flushParagraph()
        val match = headingRegex.find(trimmed)!!
        blocks += MdBlock.Heading(match.groupValues[1].length, match.groupValues[2])
      }
      bulletRegex.matches(line) -> {
        flushParagraph()
        val match = bulletRegex.find(line)!!
        blocks += MdBlock.ListItem("•", match.groupValues[2], indentOf(match.groupValues[1]))
      }
      numberedRegex.matches(line) -> {
        flushParagraph()
        val match = numberedRegex.find(line)!!
        blocks += MdBlock.ListItem("${match.groupValues[2]}.", match.groupValues[3], indentOf(match.groupValues[1]))
      }
      else -> {
        if (paragraph.isNotEmpty()) paragraph.append(' ')
        paragraph.append(trimmed)
      }
    }
    i++
  }
  flushParagraph()
  return blocks
}

private fun indentOf(leading: String): Int = (leading.replace("\t", "    ").length / 2).coerceAtMost(3)

/** Turns inline Markdown (bold, italic, code) into styled text. */
fun parseInline(text: String, codeStyle: SpanStyle = SpanStyle(fontFamily = FontFamily.Monospace)): AnnotatedString =
  buildAnnotatedString {
    var i = 0
    while (i < text.length) {
      when {
        text.startsWith("`", i) -> {
          val end = text.indexOf('`', i + 1)
          if (end > i) {
            withStyle(codeStyle) { append(text.substring(i + 1, end)) }
            i = end + 1
          } else {
            append(text[i]); i++
          }
        }
        text[i] == '$' && mathEnd(text, i) > 0 -> {
          val end = mathEnd(text, i)
          val inner = if (text.startsWith("$$", i)) text.substring(i + 2, end) else text.substring(i + 1, end)
          append(latexToText(inner))
          i = end + if (text.startsWith("$$", i)) 2 else 1
        }
        text.startsWith("**", i) || text.startsWith("__", i) -> {
          val marker = text.substring(i, i + 2)
          val end = text.indexOf(marker, i + 2)
          if (end > i + 2) {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) {
              append(parseInline(text.substring(i + 2, end), codeStyle))
            }
            i = end + 2
          } else {
            append(marker); i += 2
          }
        }
        (text[i] == '*' || text[i] == '_') && isItalicOpener(text, i) -> {
          val end = text.indexOf(text[i], i + 1)
          if (end > i + 1 && !text[end - 1].isWhitespace()) {
            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
              append(parseInline(text.substring(i + 1, end), codeStyle))
            }
            i = end + 1
          } else {
            append(text[i]); i++
          }
        }
        else -> {
          append(text[i]); i++
        }
      }
    }
  }

/**
 * Index of the closing `$` (or `$$`) for math starting at [start], or -1. Inline math must not
 * start or end with a space, so prices like "$5 and $10" are left alone.
 */
private fun mathEnd(text: String, start: Int): Int {
  val display = text.startsWith("$$", start)
  val open = if (display) 2 else 1
  val end = text.indexOf(if (display) "$$" else "$", start + open)
  if (end <= start + open) return -1
  val inner = text.substring(start + open, end)
  if (!display && (inner.first().isWhitespace() || inner.last().isWhitespace())) return -1
  return end
}

private val latexSymbols = mapOf(
  "\\times" to "×", "\\cdot" to "·", "\\div" to "÷", "\\pm" to "±",
  "\\leq" to "≤", "\\le" to "≤", "\\geq" to "≥", "\\ge" to "≥", "\\neq" to "≠", "\\ne" to "≠",
  "\\approx" to "≈", "\\infty" to "∞", "\\rightarrow" to "→", "\\to" to "→", "\\leftarrow" to "←",
  "\\Rightarrow" to "⇒", "\\sum" to "Σ", "\\pi" to "π", "\\theta" to "θ", "\\alpha" to "α",
  "\\beta" to "β", "\\lambda" to "λ", "\\sqrt" to "√", "\\ldots" to "…", "\\dots" to "…",
  "\\quad" to " ", "\\," to " ", "\\;" to " ",
)
private val fracRegex = Regex("""\\frac\{([^{}]*)\}\{([^{}]*)\}""")
private val textCmdRegex = Regex("""\\(?:text|mathrm|mathbf|operatorname)\{([^{}]*)\}""")
private val supRegex = Regex("""\^\{([^{}]*)\}""")
private val subRegex = Regex("""_\{([^{}]*)\}""")

/** Turns simple LaTeX math into readable plain text: `5 \times 4` -> `5 × 4`. */
fun latexToText(latex: String): String {
  var s = latex.trim()
  s = fracRegex.replace(s) { "${it.groupValues[1]}/${it.groupValues[2]}" }
  s = textCmdRegex.replace(s) { it.groupValues[1] }
  // Longest commands first so "\leq" wins over "\le".
  latexSymbols.entries.sortedByDescending { it.key.length }.forEach { (cmd, symbol) ->
    s = Regex(Regex.escape(cmd) + """(?![A-Za-z])""").replace(s, Regex.escapeReplacement(symbol))
  }
  s = supRegex.replace(s) { "^" + it.groupValues[1] }
  s = subRegex.replace(s) { it.groupValues[1] }
  return s.replace("{", "").replace("}", "").replace(Regex(" {2,}"), " ")
}

// An italic marker must be followed by a non-space, and "_" must not sit inside a word (snake_case).
private fun isItalicOpener(text: String, i: Int): Boolean {
  val next = text.getOrNull(i + 1) ?: return false
  if (next.isWhitespace()) return false
  if (text[i] == '_') {
    val prev = text.getOrNull(i - 1)
    if (prev != null && prev.isLetterOrDigit()) return false
  }
  return true
}

/** Renders Markdown with the app's typography. */
@Composable
fun MarkdownText(markdown: String, modifier: Modifier = Modifier) {
  val blocks = remember(markdown) { parseMarkdown(markdown) }
  val codeBackground = MaterialTheme.colorScheme.surfaceVariant
  val codeStyle = SpanStyle(fontFamily = FontFamily.Monospace, background = codeBackground)
  val typography = MaterialTheme.typography

  Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
    blocks.forEach { block ->
      when (block) {
        is MdBlock.Heading -> Text(
          text = parseInline(block.text, codeStyle),
          style = when (block.level) {
            1 -> typography.headlineSmall
            2 -> typography.titleLarge
            else -> typography.titleMedium
          },
          modifier = Modifier.padding(top = 4.dp),
        )
        is MdBlock.Paragraph -> Text(parseInline(block.text, codeStyle), style = typography.bodyLarge)
        is MdBlock.ListItem -> Row(modifier = Modifier.padding(start = (block.indent * 16).dp)) {
          Text(
            block.marker,
            style = typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(if (block.marker == "•") 18.dp else 26.dp),
          )
          Text(parseInline(block.text, codeStyle), style = typography.bodyLarge)
        }
        is MdBlock.Code -> Text(
          text = block.code,
          style = typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
          softWrap = false,
          modifier = Modifier
            .fillMaxWidth()
            .background(codeBackground, RoundedCornerShape(12.dp))
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        )
        MdBlock.Rule -> HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
    }
  }
}
