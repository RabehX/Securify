package io.github.rabehx.securify.feature.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

@Composable
fun MarkdownText(
    markdown: String,
    modifier: Modifier = Modifier,
    color: Color = colorScheme.onSurface,
    skipFirstHeader: Boolean = true,
) {
    val linkColor = colorScheme.primary
    val codeBackground = color.copy(alpha = 0.12f)
    val blocks = remember(markdown, skipFirstHeader, linkColor, codeBackground) {
        val parsed = parseMarkdownBlocks(markdown)
        val titleIndex = if (skipFirstHeader) parsed.indexOfFirst { it is MarkdownBlock.Header && it.level == 1 } else -1
        parsed.mapIndexedNotNull { index, block ->
            if (index == titleIndex) return@mapIndexedNotNull null
            when (block) {
                is MarkdownBlock.Header -> RenderedBlock.Header(
                    level = block.level,
                    text = parseInlineMarkdown(block.text, linkColor, codeBackground),
                )

                is MarkdownBlock.Paragraph -> RenderedBlock.Paragraph(
                    text = parseInlineMarkdown(block.text, linkColor, codeBackground),
                )

                is MarkdownBlock.ListItem -> RenderedBlock.ListItem(
                    text = parseInlineMarkdown(block.text, linkColor, codeBackground),
                    bullet = block.bullet,
                    indent = block.indent,
                )

                MarkdownBlock.Divider -> RenderedBlock.Divider
                MarkdownBlock.Blank -> RenderedBlock.Blank
            }
        }
    }

    val textColor = color.copy(alpha = 0.9f)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        blocks.forEach { block ->
            when (block) {
                is RenderedBlock.Header -> {
                    val isMajor = block.level <= 2
                    if (isMajor) Spacer(Modifier.height(8.dp))
                    Text(
                        text = block.text,
                        style = when (block.level) {
                            1 -> typography.headlineMediumEmphasized
                            2 -> typography.titleLargeEmphasized
                            3 -> typography.titleMediumEmphasized
                            else -> typography.titleSmallEmphasized
                        },
                        color = color,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (isMajor) Spacer(Modifier.height(2.dp))
                }

                is RenderedBlock.Paragraph -> Text(
                    text = block.text,
                    style = typography.bodyMedium,
                    color = textColor,
                    modifier = Modifier.fillMaxWidth(),
                )

                is RenderedBlock.ListItem -> Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = (8 + block.indent * 16).dp),
                ) {
                    Text(
                        text = block.bullet,
                        style = typography.bodyMediumEmphasized,
                        color = linkColor,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = block.text,
                        style = typography.bodyMedium,
                        color = textColor,
                        modifier = Modifier.weight(1f),
                    )
                }

                RenderedBlock.Divider -> HorizontalDivider(
                    color = colorScheme.outlineVariant.copy(alpha = 0.5f),
                    modifier = Modifier.padding(vertical = 4.dp),
                )

                RenderedBlock.Blank -> Spacer(Modifier.height(6.dp))
            }
        }
    }
}

private sealed interface RenderedBlock {
    data class Header(val level: Int, val text: AnnotatedString) : RenderedBlock
    data class Paragraph(val text: AnnotatedString) : RenderedBlock
    data class ListItem(val text: AnnotatedString, val bullet: String, val indent: Int) : RenderedBlock
    data object Divider : RenderedBlock
    data object Blank : RenderedBlock
}

internal sealed interface MarkdownBlock {
    data class Header(val level: Int, val text: String) : MarkdownBlock
    data class Paragraph(val text: String) : MarkdownBlock
    data class ListItem(val text: String, val bullet: String = "•", val indent: Int = 0) : MarkdownBlock
    data object Divider : MarkdownBlock
    data object Blank : MarkdownBlock
}

private val horizontalRuleRegex = Regex("^\\s*(-{3,}|\\*{3,}|_{3,})\\s*$")
private val headerRegex = Regex("^\\s*(#{1,6})\\s+(.*)")
private val unorderedListRegex = Regex("^(\\s*)[*\\-+]\\s+(.*)")
private val orderedListRegex = Regex("^(\\s*)(\\d+[.)]) (.*)")
private val inlineTokenRegex = Regex("`([^`]+)`|\\*\\*\\*(.+?)\\*\\*\\*|\\*\\*(.+?)\\*\\*|\\*([^*]+)\\*|\\[([^\\]]+)]\\(([^)]+)\\)")

internal fun parseMarkdownBlocks(markdown: String): List<MarkdownBlock> {
    val blocks = mutableListOf<MarkdownBlock>()
    val paragraphBuffer = StringBuilder()

    fun flushParagraph() {
        if (paragraphBuffer.isNotEmpty()) {
            blocks += MarkdownBlock.Paragraph(paragraphBuffer.toString().trim())
            paragraphBuffer.clear()
        }
    }

    for (line in markdown.lineSequence()) {
        val trimmedEnd = line.trimEnd()
        if (trimmedEnd.isBlank()) {
            flushParagraph()
            blocks += MarkdownBlock.Blank
            continue
        }

        val block = when {
            horizontalRuleRegex.matches(trimmedEnd) -> MarkdownBlock.Divider
            else -> headerRegex.matchEntire(trimmedEnd)?.let {
                MarkdownBlock.Header(it.groupValues[1].length, it.groupValues[2].trim())
            } ?: unorderedListRegex.matchEntire(trimmedEnd)?.let {
                MarkdownBlock.ListItem(text = it.groupValues[2].trim(), indent = it.groupValues[1].length / 2)
            } ?: orderedListRegex.matchEntire(trimmedEnd)?.let {
                MarkdownBlock.ListItem(
                    text = it.groupValues[3].trim(),
                    bullet = it.groupValues[2],
                    indent = it.groupValues[1].length / 2,
                )
            }
        }

        if (block != null) {
            flushParagraph()
            blocks += block
        } else {
            if (paragraphBuffer.isNotEmpty()) paragraphBuffer.append(' ')
            paragraphBuffer.append(trimmedEnd.trimStart())
        }
    }
    flushParagraph()
    return blocks
}

internal fun parseInlineMarkdown(text: String, linkColor: Color, codeBackground: Color): AnnotatedString =
    buildAnnotatedString { appendInline(text, linkColor, codeBackground) }

private fun AnnotatedString.Builder.appendInline(text: String, linkColor: Color, codeBackground: Color) {
    var cursor = 0
    for (match in inlineTokenRegex.findAll(text)) {
        if (match.range.first > cursor) {
            append(text.substring(cursor, match.range.first))
        }
        when {
            match.groups[1] != null -> withStyle(
                SpanStyle(fontWeight = FontWeight.Medium, background = codeBackground),
            ) {
                append(match.groupValues[1])
            }

            match.groups[2] != null -> withStyle(
                SpanStyle(fontWeight = FontWeight.Bold, fontStyle = FontStyle.Italic),
            ) {
                appendInline(match.groupValues[2], linkColor, codeBackground)
            }

            match.groups[3] != null -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                appendInline(match.groupValues[3], linkColor, codeBackground)
            }

            match.groups[4] != null -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                appendInline(match.groupValues[4], linkColor, codeBackground)
            }

            match.groups[5] != null -> {
                val link = LinkAnnotation.Url(
                    url = match.groupValues[6],
                    styles = TextLinkStyles(
                        style = SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline),
                    ),
                )
                withLink(link) { append(match.groupValues[5]) }
            }
        }
        cursor = match.range.last + 1
    }
    if (cursor < text.length) {
        append(text.substring(cursor))
    }
}
