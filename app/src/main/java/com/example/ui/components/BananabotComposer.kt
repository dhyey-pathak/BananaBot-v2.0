package com.example.ui.components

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.BananaBgDeep
import com.example.ui.theme.BananaError
import com.example.ui.theme.BananaFooterMuted
import com.example.ui.theme.BananaInk
import com.example.ui.theme.BananaModeOffBg
import com.example.ui.theme.BananaModeOffBorder
import com.example.ui.theme.BananaModeOffText
import com.example.ui.theme.BananaModeOnBg
import com.example.ui.theme.BananaModeOnBorder
import com.example.ui.theme.BananaPaperBorder
import com.example.ui.theme.BananaParchment
import com.example.ui.theme.BananaPlaceholderInk
import com.example.ui.theme.BananaYellow
import com.example.ui.theme.BananaYellowBright

@Composable
fun BananabotComposer(
    draftText: String,
    deepMode: Boolean,
    isBusy: Boolean,
    inputError: String?,
    onDraftChange: (String) -> Unit,
    onToggleDeepMode: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color.Transparent, BananaBgDeep.copy(alpha = 0.94f), BananaBgDeep)
                )
            )
            .imePadding()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 820.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!inputError.isNullOrBlank()) {
                Text(
                    text = inputError,
                    style = MaterialTheme.typography.bodySmall.copy(color = BananaError),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Warm parchment composer card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(19.dp))
                    .background(BananaParchment)
                    .border(
                        width = if (isFocused) 1.5.dp else 1.dp,
                        color = if (isFocused) Color(0xFF8A783C) else BananaPaperBorder,
                        shape = RoundedCornerShape(19.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    if (draftText.isEmpty()) {
                        Text(
                            text = stringResource(R.string.composer_placeholder),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = BananaPlaceholderInk
                            )
                        )
                    }
                    BasicTextField(
                        value = draftText,
                        onValueChange = onDraftChange,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = BananaInk,
                            lineHeight = 22.sp
                        ),
                        cursorBrush = SolidColor(BananaInk),
                        maxLines = 6,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Send
                        ),
                        keyboardActions = KeyboardActions(
                            onSend = { if (!isBusy) onSend() }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isFocused = it.isFocused }
                            .testTag("message_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Deep reasoning mode toggle pill (min 48.dp touch target)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (deepMode) BananaModeOnBg else BananaModeOffBg)
                            .border(
                                1.dp,
                                if (deepMode) BananaModeOnBorder else BananaModeOffBorder,
                                RoundedCornerShape(999.dp)
                            )
                            .clickable(onClick = onToggleDeepMode)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("mode_toggle_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(
                                if (deepMode) R.string.mode_deep_on else R.string.mode_standard
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = if (deepMode) BananaYellowBright else BananaModeOffText,
                                fontSize = 11.sp
                            )
                        )
                    }

                    // Send button (min 48.dp touch target)
                    Row(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(11.dp))
                            .background(
                                if (isBusy) BananaYellow.copy(alpha = 0.55f) else BananaYellow
                            )
                            .clickable(enabled = !isBusy, onClick = onSend)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("send_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = BananaBgDeep,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp)
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.send_label),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = BananaBgDeep,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = stringResource(R.string.cd_send_message),
                                tint = BananaBgDeep,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = stringResource(R.string.disclaimer),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = BananaFooterMuted,
                    fontSize = 10.sp,
                    lineHeight = 13.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
    }
}
