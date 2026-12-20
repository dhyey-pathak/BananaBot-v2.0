package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.ai.SuggestionPrompt
import com.example.data.ChatMessageEntity
import com.example.ui.theme.BananaAmber
import com.example.ui.theme.BananaAssistantText
import com.example.ui.theme.BananaAvatarBg
import com.example.ui.theme.BananaClubInk
import com.example.ui.theme.BananaDotPattern
import com.example.ui.theme.BananaError
import com.example.ui.theme.BananaEyebrowBg
import com.example.ui.theme.BananaEyebrowBorder
import com.example.ui.theme.BananaEyebrowInk
import com.example.ui.theme.BananaGreen
import com.example.ui.theme.BananaHardShadow
import com.example.ui.theme.BananaInk
import com.example.ui.theme.BananaInkMuted
import com.example.ui.theme.BananaInkShadow
import com.example.ui.theme.BananaInkStrong
import com.example.ui.theme.BananaLabelMuted
import com.example.ui.theme.BananaLineSubtle
import com.example.ui.theme.BananaMuted
import com.example.ui.theme.BananaPaper
import com.example.ui.theme.BananaPaperBorder
import com.example.ui.theme.BananaParchment
import com.example.ui.theme.BananaScrapGold
import com.example.ui.theme.BananaScrapInk
import com.example.ui.theme.BananaScrapTan
import com.example.ui.theme.BananaSuggestionMuted
import com.example.ui.theme.BananaTape
import com.example.ui.theme.BananaUserAvatarBg
import com.example.ui.theme.BananaUserAvatarInk
import com.example.ui.theme.BananaUserBorder
import com.example.ui.theme.BananaUserBubble
import com.example.ui.theme.BananaYellow
import com.example.ui.theme.MonoFontFamily
import kotlinx.coroutines.delay

fun Modifier.paperDotBackground(): Modifier = this.drawBehind {
    val step = 16.dp.toPx()
    val radius = 1.1.dp.toPx()
    var y = 0f
    while (y < size.height) {
        var x = 0f
        while (x < size.width) {
            drawCircle(
                color = BananaDotPattern,
                radius = radius,
                center = Offset(x, y)
            )
            x += step
        }
        y += step
    }
}

@Composable
fun WelcomePaperCutCard(
    compact: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "banana_drift")
    val driftOneY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -11f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_one_y"
    )
    val driftOneRot by infiniteTransition.animateFloat(
        initialValue = -22f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_one_rot"
    )
    val driftTwoY by infiniteTransition.animateFloat(
        initialValue = -9f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_two_y"
    )
    val driftTwoRot by infiniteTransition.animateFloat(
        initialValue = 22f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift_two_rot"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = if (compact) 14.dp else 28.dp, vertical = 22.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 660.dp)
                .fillMaxWidth()
        ) {
            // Hard paper-cut offset shadow behind hero card
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .offset(x = 8.dp, y = 10.dp)
                    .graphicsLayer { rotationZ = -0.8f }
                    .background(BananaHardShadow, RoundedCornerShape(4.dp))
            )

            // Main cream paper card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer { rotationZ = -0.7f }
                    .clip(RoundedCornerShape(4.dp))
                    .background(BananaPaper)
                    .border(1.dp, BananaPaperBorder.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                    .drawBehind {
                        // Subtle ruled horizontal paper texture
                        val lineGap = 6.dp.toPx()
                        var y = lineGap
                        while (y < size.height) {
                            drawLine(
                                color = Color(0x0D6D5730),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f
                            )
                            y += lineGap
                        }
                    }
                    .padding(
                        horizontal = if (compact) 22.dp else 36.dp,
                        vertical = if (compact) 34.dp else 40.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Eyebrow pill
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(BananaEyebrowBg)
                            .border(1.dp, BananaEyebrowBorder, RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.welcome_eyebrow),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = BananaEyebrowInk,
                                fontSize = if (compact) 9.sp else 10.sp,
                                letterSpacing = 1.sp
                            )
                        )
                    }

                    // Exact signature headline: "Jai baba Dhyey ki!"
                    Text(
                        text = buildAnnotatedString {
                            append(stringResource(R.string.welcome_title_prefix))
                            withStyle(SpanStyle(color = BananaAmber)) {
                                append(stringResource(R.string.welcome_title_accent))
                            }
                            append(stringResource(R.string.welcome_title_suffix))
                        },
                        style = (if (compact) MaterialTheme.typography.displayMedium else MaterialTheme.typography.displayLarge).copy(
                            color = BananaInkStrong,
                            shadow = Shadow(
                                color = BananaInkShadow,
                                offset = Offset(3f, 3f),
                                blurRadius = 0f
                            ),
                            fontSize = if (compact) 32.sp else 48.sp,
                            lineHeight = if (compact) 36.sp else 52.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    // Exact signature tagline: "Ask me whatever want bruh"
                    Text(
                        text = stringResource(R.string.welcome_tagline),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = BananaInkMuted,
                            fontSize = if (compact) 14.sp else 15.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Masking tape strip centered at top
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(x = (-10).dp, y = (-12).dp)
                    .rotate(-4f)
                    .width(96.dp)
                    .height(22.dp)
                    .background(BananaTape.copy(alpha = 0.88f), RoundedCornerShape(2.dp))
                    .zIndex(2f)
            )

            // "NO LIMITS" scrap top-right
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-14).dp)
                    .rotate(7f)
                    .zIndex(3f)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 4.dp)
                        .background(BananaHardShadow)
                )
                Box(
                    modifier = Modifier
                        .background(BananaScrapTan)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = stringResource(R.string.scrap_no_limits),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = BananaScrapInk,
                            fontSize = 9.sp,
                            lineHeight = 10.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // "THINK LOUD." scrap bottom-left
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(x = if (compact) (-6).dp else (-18).dp, y = 16.dp)
                    .rotate(-9f)
                    .zIndex(3f)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 3.dp, y = 4.dp)
                        .background(BananaHardShadow)
                )
                Box(
                    modifier = Modifier
                        .background(BananaScrapGold)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = stringResource(R.string.scrap_think_loud),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = BananaScrapInk,
                            fontSize = 9.sp,
                            lineHeight = 10.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // "✳ BANANA CLUB ✳" stamp bottom-right
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = if (compact) 4.dp else 14.dp, y = 14.dp)
                    .rotate(5f)
                    .zIndex(3f)
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .offset(x = 2.dp, y = 4.dp)
                        .background(BananaHardShadow)
                )
                Box(
                    modifier = Modifier
                        .background(BananaTape)
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = stringResource(R.string.banana_club_badge),
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = BananaClubInk,
                            fontSize = 8.sp,
                            letterSpacing = 1.2.sp
                        )
                    )
                }
            }

            // Floating animated banana left
            Text(
                text = "🍌",
                fontSize = if (compact) 30.sp else 44.sp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .offset(
                        x = if (compact) (-10).dp else (-24).dp,
                        y = (-24).dp
                    )
                    .graphicsLayer {
                        translationY = driftOneY * density
                        rotationZ = driftOneRot
                    }
                    .zIndex(4f)
            )

            // Floating animated banana right
            Text(
                text = "🍌",
                fontSize = if (compact) 28.sp else 42.sp,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(
                        x = if (compact) 10.dp else 22.dp,
                        y = 14.dp
                    )
                    .graphicsLayer {
                        translationY = driftTwoY * density
                        rotationZ = driftTwoRot
                    }
                    .zIndex(4f)
            )
        }
    }
}

@Composable
fun SuggestionGrid(
    suggestions: List<SuggestionPrompt>,
    twoColumns: Boolean,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val rows = if (twoColumns) suggestions.chunked(2) else suggestions.map { listOf(it) }
    Column(
        modifier = modifier
            .widthIn(max = 690.dp)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        rows.forEachIndexed { rowIndex, rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEachIndexed { colIndex, item ->
                    val index = if (twoColumns) rowIndex * 2 + colIndex else rowIndex
                    SuggestionPaperCard(
                        item = item,
                        onClick = { onSuggestionClick(item.prompt) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("suggestion_card_$index")
                    )
                }
            }
        }
    }
}

@Composable
private fun SuggestionPaperCard(
    item: SuggestionPrompt,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .offset(x = 3.dp, y = 4.dp)
                .background(BananaHardShadow, shape)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(BananaParchment)
                .border(1.dp, BananaPaperBorder, shape)
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleSmall.copy(
                    color = BananaInk,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = item.subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = BananaSuggestionMuted
                )
            )
        }
    }
}

@Composable
fun MessageItem(
    message: ChatMessageEntity,
    modifier: Modifier = Modifier
) {
    val isUser = message.role == "user"
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            delay(1400)
            copied = false
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        if (!isUser) {
            BananaAvatar()
            Spacer(modifier = Modifier.width(11.dp))
        }

        Column(
            modifier = Modifier.widthIn(max = 680.dp),
            horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 5.dp, start = 2.dp, end = 2.dp)
            ) {
                Text(
                    text = if (isUser) "YOU" else "BANANABOT",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = BananaLabelMuted,
                        fontSize = 9.sp,
                        letterSpacing = 1.sp
                    )
                )
                if (!isUser && !message.isError) {
                    val badgeLabel = if (message.mode == "deep") "DEEP" else "STD"
                    Text(
                        text = badgeLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (message.mode == "deep") BananaYellow else BananaMuted,
                            fontSize = 8.sp,
                            letterSpacing = 0.8.sp
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(BananaLineSubtle)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }

            if (isUser) {
                val bubbleShape = RoundedCornerShape(
                    topStart = 15.dp,
                    topEnd = 5.dp,
                    bottomEnd = 15.dp,
                    bottomStart = 15.dp
                )
                Box(
                    modifier = Modifier
                        .clip(bubbleShape)
                        .background(BananaUserBubble)
                        .border(1.dp, BananaUserBorder, bubbleShape)
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    SelectionContainer {
                        Text(
                            text = message.content,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = BananaInk,
                                lineHeight = 22.sp
                            )
                        )
                    }
                }
            } else if (message.isError) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(BananaError.copy(alpha = 0.14f))
                        .border(1.dp, BananaError.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                ) {
                    Text(
                        text = message.content,
                        style = MaterialTheme.typography.bodyMedium.copy(color = BananaAssistantText)
                    )
                }
            } else {
                SelectionContainer {
                    MarkdownText(
                        markdown = message.content,
                        textColor = BananaAssistantText,
                        modifier = Modifier.padding(top = 2.dp, bottom = 2.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            clipboard.setText(AnnotatedString(message.content))
                            copied = true
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                        .testTag("copy_response_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = if (copied) Icons.Outlined.Check else Icons.Outlined.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_response),
                        tint = if (copied) BananaYellow else BananaLabelMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(if (copied) R.string.copied else R.string.copy_response),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (copied) BananaYellow else BananaLabelMuted,
                            fontFamily = MonoFontFamily
                        )
                    )
                }
            }
        }

        if (isUser) {
            Spacer(modifier = Modifier.width(10.dp))
            UserAvatar()
        }
    }
}

@Composable
fun StreamingAssistantBubble(
    streamingText: String,
    deepMode: Boolean,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "typing_pulse")
    val alpha by pulseTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        BananaAvatar()
        Spacer(modifier = Modifier.width(11.dp))
        Column(modifier = Modifier.widthIn(max = 680.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(bottom = 5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .graphicsLayer { this.alpha = alpha }
                        .background(if (deepMode) BananaYellow else BananaGreen, CircleShape)
                )
                Text(
                    text = stringResource(if (deepMode) R.string.typing_deep else R.string.typing_standard),
                    style = MaterialTheme.typography.labelSmall.copy(color = BananaMuted)
                )
            }
            if (streamingText.isNotBlank()) {
                MarkdownText(
                    markdown = streamingText,
                    textColor = BananaAssistantText
                )
            } else {
                Canvas(modifier = Modifier.height(14.dp).width(44.dp)) {
                    for (i in 0..2) {
                        val dotAlpha = if (i == 1) alpha else (1.2f - alpha).coerceIn(0.3f, 1f)
                        drawCircle(
                            color = BananaYellow.copy(alpha = dotAlpha),
                            radius = 3.5.dp.toPx(),
                            center = Offset(x = (i * 14 + 6).dp.toPx(), y = size.height / 2f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BananaAvatar() {
    Surface(
        modifier = Modifier.size(32.dp),
        shape = RoundedCornerShape(11.dp),
        color = BananaAvatarBg
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(text = "🍌", fontSize = 16.sp)
        }
    }
}

@Composable
private fun UserAvatar() {
    Surface(
        modifier = Modifier.size(32.dp),
        shape = RoundedCornerShape(11.dp),
        color = BananaUserAvatarBg
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "YOU",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = BananaUserAvatarInk,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.2.sp
                )
            )
        }
    }
}
