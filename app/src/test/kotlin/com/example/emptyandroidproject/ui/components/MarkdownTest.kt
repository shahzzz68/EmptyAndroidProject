package com.example.emptyandroidproject.ui.components

import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownTest {

  @Test
  fun parsesBlocks() {
    val md = """
      ### What is Recursion?

      A function that **calls itself**
      on a smaller input.

      * First rule
        - nested
      2. Second step
      ---
      ```kotlin
      fun f(n: Int) = n
      ```
    """.trimIndent()

    assertEquals(
      listOf(
        MdBlock.Heading(3, "What is Recursion?"),
        MdBlock.Paragraph("A function that **calls itself** on a smaller input."),
        MdBlock.ListItem("•", "First rule", 0),
        MdBlock.ListItem("•", "nested", 1),
        MdBlock.ListItem("2.", "Second step", 0),
        MdBlock.Rule,
        MdBlock.Code("fun f(n: Int) = n"),
      ),
      parseMarkdown(md),
    )
  }

  @Test
  fun inline_boldItalicCode() {
    val text = parseInline("a **bold** and *it* plus `x = 1`")
    assertEquals("a bold and it plus x = 1", text.text)

    val bold = text.spanStyles.single { it.item.fontWeight == FontWeight.SemiBold }
    assertEquals("bold", text.text.substring(bold.start, bold.end))
    val italic = text.spanStyles.single { it.item.fontStyle == FontStyle.Italic }
    assertEquals("it", text.text.substring(italic.start, italic.end))
  }

  @Test
  fun inline_math() {
    assertEquals(
      "So 5! = 5 × 4 × 3 × 2 × 1 = 120.",
      parseInline("So \$5! = 5 \\times 4 \\times 3 \\times 2 \\times 1 = 120\$.").text,
    )
    assertEquals("n ≤ 1 and 1/2", parseInline("\$n \\le 1\$ and \$\\frac{1}{2}\$").text)
    assertEquals("costs \$5 and \$10", parseInline("costs \$5 and \$10").text)
  }

  @Test
  fun inline_leavesUnmatchedAndSnakeCaseAlone() {
    assertEquals("2 * 3 = 6", parseInline("2 * 3 = 6").text)
    assertEquals("snake_case_name", parseInline("snake_case_name").text)
    assertEquals("open **bold", parseInline("open **bold").text)
    assertTrue(parseInline("snake_case_name").spanStyles.isEmpty())
  }
}
