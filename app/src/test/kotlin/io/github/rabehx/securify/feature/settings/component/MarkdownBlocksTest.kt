package io.github.rabehx.securify.feature.settings.component

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownBlocksTest {

    @Test
    fun `parses headers, lists, rules and merges wrapped paragraph lines`() {
        val blocks = parseMarkdownBlocks(
            """
            # Title
            first line
            second line

            - item
              - nested
            1. one
            ---
            ## Sub
            """.trimIndent(),
        )

        assertEquals(
            listOf(
                MarkdownBlock.Header(1, "Title"),
                MarkdownBlock.Paragraph("first line second line"),
                MarkdownBlock.Blank,
                MarkdownBlock.ListItem("item"),
                MarkdownBlock.ListItem("nested", indent = 1),
                MarkdownBlock.ListItem("one", bullet = "1."),
                MarkdownBlock.Divider,
                MarkdownBlock.Header(2, "Sub"),
            ),
            blocks,
        )
    }

    @Test
    fun `parses inline bold, italic, code, links and unclosed delimiters`() {
        val result = parseInlineMarkdown(
            text = "See **bold [Google](https://google.com)**, *italic*, `foss` and **unclosed",
            linkColor = Color.Blue,
            codeBackground = Color.Gray,
        )

        assertEquals("See bold Google, italic, foss and **unclosed", result.text)
        assertTrue(result.spanStyles.any { it.item.fontWeight == FontWeight.Bold })
        assertTrue(result.spanStyles.any { it.item.fontStyle == FontStyle.Italic })
        assertTrue(result.spanStyles.any { it.item.background == Color.Gray })
        val links = result.getLinkAnnotations(0, result.length)
        assertEquals(1, links.size)
        assertEquals("https://google.com", (links.single().item as LinkAnnotation.Url).url)
    }
}
