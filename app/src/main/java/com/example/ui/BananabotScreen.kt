package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.BananabotPrompts
import com.example.ui.components.BananabotComposer
import com.example.ui.components.BananabotSidebarContent
import com.example.ui.components.MessageItem
import com.example.ui.components.StreamingAssistantBubble
import com.example.ui.components.SuggestionGrid
import com.example.ui.components.WelcomePaperCutCard
import com.example.ui.components.paperDotBackground
import com.example.ui.theme.BananaBg
import com.example.ui.theme.BananaGreen
import com.example.ui.theme.BananaLine
import com.example.ui.theme.BananaModelPillBg
import com.example.ui.theme.BananaMuted
import com.example.ui.theme.BananaNewChatBorder
import com.example.ui.theme.BananaText
import com.example.ui.theme.BananaTopbar
import com.example.ui.theme.BananaYellow
import com.example.ui.theme.BananaYellowBright
import kotlinx.coroutines.launch

@Composable
fun BananabotScreen(viewModel: BananabotViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val memoryText = stringResource(R.string.memory_explanation)

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BananaBg)
            .paperDotBackground()
    ) {
        val isWide = maxWidth >= 720.dp

        val sidebarBlock: @Composable (Modifier) -> Unit = { mod ->
            BananabotSidebarContent(
                selectedNav = uiState.selectedNav,
                deepMode = uiState.deepMode,
                sessions = uiState.sessions,
                activeSessionId = uiState.activeSessionId,
                onNewChat = {
                    viewModel.startNewChat()
                    if (!isWide) scope.launch { drawerState.close() }
                },
                onSelectAssistant = {
                    viewModel.selectNav(NavSection.ASSISTANT)
                    if (!isWide) scope.launch { drawerState.close() }
                },
                onToggleDeepReasoning = {
                    viewModel.toggleDeepMode()
                },
                onOpenMemoryInfo = {
                    viewModel.postMemoryExplanation(memoryText)
                    if (!isWide) scope.launch { drawerState.close() }
                },
                onSelectSession = { id ->
                    viewModel.selectSession(id)
                    if (!isWide) scope.launch { drawerState.close() }
                },
                onDeleteSession = { id -> viewModel.deleteSession(id) },
                modifier = mod
            )
        }

        val mainPane: @Composable () -> Unit = {
            BananabotMainPane(
                uiState = uiState,
                isWide = isWide,
                onOpenDrawer = { scope.launch { drawerState.open() } },
                onNewChat = { viewModel.startNewChat() },
                onSuggestionClick = { viewModel.applySuggestion(it) },
                onDraftChange = { viewModel.updateDraft(it) },
                onToggleDeepMode = { viewModel.toggleDeepMode() },
                onSend = { viewModel.sendMessage() }
            )
        }

        if (isWide) {
            Row(modifier = Modifier.fillMaxSize()) {
                sidebarBlock(Modifier.width(260.dp))
                VerticalDivider(color = BananaLine)
                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    mainPane()
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = Color.Transparent,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier.width(292.dp)
                    ) {
                        sidebarBlock(Modifier.fillMaxWidth())
                    }
                }
            ) {
                mainPane()
            }
        }
    }
}

@Composable
private fun BananabotMainPane(
    uiState: BananabotUiState,
    isWide: Boolean,
    onOpenDrawer: () -> Unit,
    onNewChat: () -> Unit,
    onSuggestionClick: (String) -> Unit,
    onDraftChange: (String) -> Unit,
    onToggleDeepMode: () -> Unit,
    onSend: () -> Unit
) {
    val listState = rememberLazyListState()
    val showWelcome = uiState.messages.isEmpty() && !uiState.isBusy

    LaunchedEffect(uiState.messages.size, uiState.isBusy, uiState.streamingText.length / 40) {
        if (uiState.messages.isNotEmpty() || uiState.isBusy) {
            val totalItems = uiState.messages.size + if (uiState.isBusy) 1 else 0
            if (totalItems > 0) {
                listState.animateScrollToItem(totalItems - 1)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Top Bar matching Bananabot 5.0
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BananaTopbar)
                    .statusBarsPadding()
                    .height(60.dp)
                    .padding(horizontal = if (isWide) 24.dp else 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!isWide) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag("drawer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Menu,
                                contentDescription = stringResource(R.string.cd_open_menu),
                                tint = BananaText
                            )
                        }
                    }
                    Text(
                        text = "✦",
                        color = BananaYellow,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(end = 4.dp)
                    )
                    Text(
                        text = stringResource(R.string.topbar_title),
                        style = MaterialTheme.typography.titleSmall.copy(
                            color = BananaText,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )
                    if (isWide) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(BananaModelPillBg)
                                .border(1.dp, BananaNewChatBorder, RoundedCornerShape(999.dp))
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.model_pill_helium),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = BananaYellowBright,
                                    fontSize = 9.sp,
                                    letterSpacing = 0.7.sp
                                )
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(BananaGreen, CircleShape)
                        )
                        Text(
                            text = stringResource(R.string.engine_online),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = BananaMuted,
                                fontSize = 11.sp
                            )
                        )
                    }
                    if (!isWide) {
                        IconButton(
                            onClick = onNewChat,
                            modifier = Modifier.testTag("topbar_new_chat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = stringResource(R.string.cd_new_chat),
                                tint = BananaYellowBright
                            )
                        }
                    }
                }
            }
            HorizontalDivider(color = BananaLine)

            // Main scrollable chat / welcome content
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = showWelcome,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = if (isWide) 32.dp else 18.dp,
                            bottom = 190.dp
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(26.dp)
                    ) {
                        item {
                            WelcomePaperCutCard(compact = !isWide)
                        }
                        item {
                            SuggestionGrid(
                                suggestions = BananabotPrompts.SUGGESTIONS,
                                twoColumns = isWide,
                                onSuggestionClick = onSuggestionClick
                            )
                        }
                    }
                }

                if (!showWelcome) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 20.dp,
                            bottom = 190.dp
                        ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        items(uiState.messages, key = { it.id }) { msg ->
                            MessageItem(
                                message = msg,
                                modifier = Modifier.widthIn(max = 820.dp)
                            )
                        }
                        if (uiState.isBusy) {
                            item(key = "streaming_indicator") {
                                StreamingAssistantBubble(
                                    streamingText = uiState.streamingText,
                                    deepMode = uiState.deepMode,
                                    modifier = Modifier.widthIn(max = 820.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Fixed bottom composer respecting IME and navigation bars
        BananabotComposer(
            draftText = uiState.draftText,
            deepMode = uiState.deepMode,
            isBusy = uiState.isBusy,
            inputError = uiState.inputError,
            onDraftChange = onDraftChange,
            onToggleDeepMode = onToggleDeepMode,
            onSend = onSend,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}
