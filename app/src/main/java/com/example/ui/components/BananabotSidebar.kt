package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ChatSessionEntity
import com.example.ui.NavSection
import com.example.ui.theme.BananaBgDeep
import com.example.ui.theme.BananaEngineCardBg
import com.example.ui.theme.BananaEngineCardBorder
import com.example.ui.theme.BananaFooterMuted
import com.example.ui.theme.BananaGreen
import com.example.ui.theme.BananaLine
import com.example.ui.theme.BananaLineSubtle
import com.example.ui.theme.BananaMuted
import com.example.ui.theme.BananaNewChatBg
import com.example.ui.theme.BananaNewChatBorder
import com.example.ui.theme.BananaSidebar
import com.example.ui.theme.BananaSidebarHover
import com.example.ui.theme.BananaText
import com.example.ui.theme.BananaYellow
import com.example.ui.theme.BananaYellowBright

@Composable
fun BananabotSidebarContent(
    selectedNav: NavSection,
    deepMode: Boolean,
    sessions: List<ChatSessionEntity>,
    activeSessionId: String?,
    onNewChat: () -> Unit,
    onSelectAssistant: () -> Unit,
    onToggleDeepReasoning: () -> Unit,
    onOpenMemoryInfo: () -> Unit,
    onSelectSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .background(BananaSidebar)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Brand Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
            modifier = Modifier.padding(horizontal = 4.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .shadow(6.dp, RoundedCornerShape(13.dp), ambientColor = BananaYellow),
                shape = RoundedCornerShape(13.dp),
                color = BananaYellow
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "🍌", fontSize = 21.sp)
                }
            }
            Column {
                Text(
                    text = stringResource(R.string.brand_name),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = BananaText,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                )
                Text(
                    text = stringResource(R.string.brand_version),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = BananaMuted,
                        fontSize = 9.sp,
                        letterSpacing = 0.9.sp
                    )
                )
            }
        }

        // New conversation button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(BananaNewChatBg)
                .border(1.dp, BananaNewChatBorder, RoundedCornerShape(13.dp))
                .clickable(onClick = onNewChat)
                .padding(horizontal = 13.dp, vertical = 13.dp)
                .testTag("new_chat_button"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = stringResource(R.string.cd_new_chat),
                tint = BananaYellowBright,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = stringResource(R.string.new_conversation),
                style = MaterialTheme.typography.labelLarge.copy(
                    color = BananaYellowBright,
                    fontSize = 13.sp
                )
            )
        }

        // Workspace Links
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = stringResource(R.string.workspace_label),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = BananaFooterMuted,
                    letterSpacing = 1.3.sp
                ),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
            SidebarNavItem(
                icon = Icons.Outlined.AutoAwesome,
                label = stringResource(R.string.nav_assistant),
                active = selectedNav == NavSection.ASSISTANT,
                onClick = onSelectAssistant
            )
            SidebarNavItem(
                icon = Icons.Outlined.Psychology,
                label = stringResource(R.string.nav_deep_reasoning) + if (deepMode) " · ON" else " · OFF",
                active = selectedNav == NavSection.DEEP_REASONING || deepMode,
                onClick = onToggleDeepReasoning
            )
            SidebarNavItem(
                icon = Icons.Outlined.Memory,
                label = stringResource(R.string.nav_context_memory),
                active = selectedNav == NavSection.CONTEXT_MEMORY,
                onClick = onOpenMemoryInfo
            )
        }

        HorizontalDivider(color = BananaLineSubtle)

        // Local Saved Conversations List (from Room)
        Text(
            text = stringResource(R.string.recent_chats_label),
            style = MaterialTheme.typography.labelMedium.copy(
                color = BananaFooterMuted,
                letterSpacing = 1.3.sp
            ),
            modifier = Modifier.padding(horizontal = 8.dp)
        )

        if (sessions.isEmpty()) {
            Text(
                text = stringResource(R.string.no_recent_chats),
                style = MaterialTheme.typography.bodySmall.copy(color = BananaMuted.copy(alpha = 0.7f)),
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(sessions, key = { it.id }) { session ->
                    val isSelected = session.id == activeSessionId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) BananaSidebarHover else Color.Transparent)
                            .clickable { onSelectSession(session.id) }
                            .padding(start = 10.dp, end = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = session.title,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = if (isSelected) BananaYellowBright else BananaText.copy(alpha = 0.85f),
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .weight(1f)
                                .padding(vertical = 12.dp)
                        )
                        IconButton(onClick = { onDeleteSession(session.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_chat),
                                tint = BananaMuted.copy(alpha = 0.7f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Engine Status Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(BananaEngineCardBg)
                .border(1.dp, BananaEngineCardBorder, RoundedCornerShape(14.dp))
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(BananaGreen, CircleShape)
                )
                Text(
                    text = stringResource(R.string.engine_online),
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = BananaText,
                        fontSize = 11.sp
                    )
                )
            }
            Text(
                text = stringResource(
                    if (deepMode) R.string.engine_detail_deep else R.string.engine_detail_standard
                ),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = BananaMuted,
                    fontSize = 10.sp,
                    lineHeight = 14.sp
                )
            )
        }

        // Sidebar footer
        Text(
            text = stringResource(R.string.sidebar_footer),
            style = MaterialTheme.typography.bodySmall.copy(
                color = BananaFooterMuted,
                fontSize = 10.sp,
                lineHeight = 15.sp
            ),
            modifier = Modifier.padding(horizontal = 4.dp)
        )
    }
}

@Composable
private fun SidebarNavItem(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) BananaEngineCardBg else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = BananaYellow,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                color = if (active) BananaText else BananaMuted,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = 12.5.sp
            )
        )
    }
}
