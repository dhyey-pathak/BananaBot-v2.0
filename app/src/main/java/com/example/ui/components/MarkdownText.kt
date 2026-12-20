package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BananaCodeBg
import com.example.ui.theme.BananaCodeHeaderBg
import com.example.ui.theme.BananaLineSubtle
import com.example.ui.theme.BananaMuted
import com.example.ui.theme.BananaYellow
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay

private sealed interface MarkdownBlock {
    data class TextBlock(val text: String) : MarkdownBlock
    data class CodeBlock(val language: String, val code: String) : MarkdownBlock
}

private fun parseMarkdownBlocks(raw: String): List<MarkdownBlock> {
    val blocks = mutableListOf<MarkdownBlock>()
    val regex = Regex("```([a-zA-Z0-9_+\\-#]*)\\s*\\n?([\\s\\S]*?)```")
    var cursor = 0
    for (match in regex.findAll(raw)) {
        if (match.range.first > cursor) {
            val before = raw.substring(cursor, match.range.first).trim('\n')
            if (before.isNotEmpty()) blocks.add(MarkdownBlock.TextBlock(before))
        }
        val lang = match.groupValues[1].trim()
        val code = match.groupValues[2].trimEnd('\n')
        blocks.add(MarkdownBlock.CodeBlock(language = lang, code = code))
        cursor = match.range.last + 1
    }
    if (cursor < raw.length) {
        val tail = raw.substring(cursor).trim('\n')
        if (tail.isNotEmpty()) blocks.add(MarkdownBlock.TextBlock(tail))
    }
    if (blocks.isEmpty() && raw.isNotEmpty()) {
        blocks.add(MarkdownBlock.TextBlock(raw))
    }
    return blocks
}

@Composable
fun MarkdownText(
    markdown: String,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    val blocks = remember(markdown) { parseMarkdownBlocks(markdown) }
    val bodyStyle = MaterialTheme.typography.bodyMedium.copy(
        color = textColor,
        lineHeight = 23.sp
    )

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        blocks.forEach { block ->
            when (block) {
                is MarkdownBlock.TextBlock -> RichTextBlock(
                    text = block.text,
                    baseStyle = bodyStyle,
                    textColor = textColor
                )
                is MarkdownBlock.CodeBlock -> CodeBlockCard(
                    language = block.language,
                    code = block.code
                )
            }
        }
    }
}

@Composable
private fun RichTextBlock(
    text: String,
    baseStyle: TextStyle,
    textColor: Color
) {
    val lines = remember(text) { text.split("\n") }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { line ->
            val trimmed = line.trimStart()
            when {
                trimmed.startsWith("### ") -> {
                    Text(
                        text = buildInlineAnnotated(trimmed.removePrefix("### "), textColor),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = BananaYellow,
                            fontSize = 14.sp
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                trimmed.startsWith("## ") -> {
                    Text(
                        text = buildInlineAnnotated(trimmed.removePrefix("## "), textColor),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = BananaYellow,
                            fontSize = 15.5.sp
                        ),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                trimmed.startsWith("# ") -> {
                    Text(
                        text = buildInlineAnnotated(trimmed.removePrefix("# "), textColor),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            color = textColor,
                            fontSize = 18.sp
                        ),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
                trimmed.startsWith("- ") || trimmed.startsWith("* ") -> {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "•",
                            style = baseStyle.copy(color = BananaYellow, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(start = 4.dp, end = 8.dp)
                        )
                        Text(
                            text = buildInlineAnnotated(trimmed.drop(2), textColor),
                            style = baseStyle,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                trimmed.isEmpty() -> Spacer(modifier = Modifier.height(4.dp))
                else -> {
                    Text(
                        text = buildInlineAnnotated(line, textColor),
                        style = baseStyle
                    )
                }
            }
        }
    }
}

private fun buildInlineAnnotated(line: String, baseColor: Color): AnnotatedString {
    val tokenRegex = Regex("(`[^`]+`|\\*\\*[^*]+\\*\\*|\\*[^*]+\\*)")
    return buildAnnotatedString {
        var cursor = 0
        for (match in tokenRegex.findAll(line)) {
            if (match.range.first > cursor) {
                append(line.substring(cursor, match.range.first))
            }
            val token = match.value
            when {
                token.startsWith("`") && token.endsWith("`") && token.length >= 2 -> {
                    withStyle(
                        SpanStyle(
                            fontFamily = MonoFontFamily,
                            fontSize = 12.5.sp,
                            color = BananaYellow,
                            background = BananaCodeBg
                        )
                    ) {
                        append(" ${token.substring(1, token.length - 1)} ")
                    }
                }
                token.startsWith("**") && token.endsWith("**") && token.length >= 4 -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) {
                        append(token.substring(2, token.length - 2))
                    }
                }
                token.startsWith("*") && token.endsWith("*") && token.length >= 2 -> {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = baseColor)) {
                        append(token.substring(1, token.length - 1))
                    }
                }
                else -> append(token)
            }
            cursor = match.range.last + 1
        }
        if (cursor < line.length) {
            append(line.substring(cursor))
        }
    }
}

@Composable
private fun CodeBlockCard(
    language: String,
    code: String
) {
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1500)
            copied = false
        }
    }

    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(BananaCodeBg)
            .border(1.dp, BananaLineSubtle, shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(BananaCodeHeaderBg)
                .padding(start = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = language.ifBlank { "code" }.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(color = BananaMuted)
            )
            IconButton(
                onClick = {
                    clipboard.setText(AnnotatedString(code))
                    copied = true
                }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.copy_code),
                        tint = if (copied) BananaYellow else BananaMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(14.dp)
        ) {
            SelectionContainer {
                Text(
                    text = code,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = MonoFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp,
                        color = Color(0xFFF3EAD7)
                    )
                )
            }
        }
    }
}
