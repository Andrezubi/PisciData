package ucb.piscidata.chat.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.findRootCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import ucb.piscidata.chat.domain.model.MessageSender
import ucb.piscidata.chat.presentation.audio.rememberAudioRecorder
import ucb.piscidata.chat.presentation.components.AiThinkingBubble
import ucb.piscidata.chat.presentation.components.ChatColors
import ucb.piscidata.chat.presentation.components.ChatDateDivider
import ucb.piscidata.chat.presentation.components.ChatEmptyState
import ucb.piscidata.chat.presentation.components.ChatErrorBanner
import ucb.piscidata.chat.presentation.components.ChatErrorEmptyState
import ucb.piscidata.chat.presentation.components.ChatHeader
import ucb.piscidata.chat.presentation.components.ChatInputBar
import ucb.piscidata.chat.presentation.components.ChatLoadingState
import ucb.piscidata.chat.presentation.components.ChatMessageBubble
import ucb.piscidata.chat.presentation.components.NewConversationDialog
import ucb.piscidata.chat.presentation.components.ScrollToBottomFab
import ucb.piscidata.chat.presentation.util.ChatDateTimeUtils
import ucb.piscidata.chat.presentation.viewmodel.ChatEffect
import ucb.piscidata.chat.presentation.viewmodel.ChatEvent
import ucb.piscidata.chat.presentation.viewmodel.ChatViewModel
import ucb.piscidata.session.SessionManager
import ucb.piscidata.ui.components.FarmSelectorHeader

@Composable
fun ChatScreen(
    viewModel: ChatViewModel = koinViewModel(),
    sessionManager: SessionManager = koinInject()
) {
    val state by viewModel.state.collectAsState()
    val farms by sessionManager.farms.collectAsState()
    val selectedFarmId by sessionManager.selectedFarmId.collectAsState()
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var expandedDropdown by remember { mutableStateOf(false) }
    val audioRecorder = rememberAudioRecorder()

    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    var bottomOccupiedByParentPx by remember { mutableIntStateOf(0) }
    val imeOverlapPx = (imeBottomPx - bottomOccupiedByParentPx).coerceAtLeast(0)
    val imeOverlapDp = with(density) { imeOverlapPx.toDp() }

    val isNearBottom by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val total = layoutInfo.totalItemsCount
            if (total == 0) {
                true
            } else {
                val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                lastVisibleIndex >= total - 2
            }
        }
    }

    var lastScrolledConversationId by remember { mutableStateOf<Int?>(null) }
    var previousMessageCount by remember { mutableIntStateOf(0) }
    var previousImeOverlapPx by remember { mutableIntStateOf(0) }
    var keepBottomOnImeOpen by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        viewModel.effect.collectLatest { effect ->
            when (effect) {
                is ChatEffect.ShowToast -> {
                    snackbarHostState.showSnackbar(effect.message)
                }
            }
        }
    }

    // Track whether user was at the bottom before IME began opening
    LaunchedEffect(isNearBottom, imeOverlapPx) {
        if (imeOverlapPx == 0) {
            keepBottomOnImeOpen = isNearBottom
        }
    }

    // Keep latest messages visible while IME opens if user was near bottom
    LaunchedEffect(imeOverlapPx) {
        val total = listState.layoutInfo.totalItemsCount
        if (imeOverlapPx > previousImeOverlapPx && keepBottomOnImeOpen && total > 0) {
            listState.scrollToItem(total - 1)
        }
        previousImeOverlapPx = imeOverlapPx
    }

    // Smart auto-scroll for conversation switches, new messages, and thinking indicator
    LaunchedEffect(state.conversationId, state.messages.size, state.isSending) {
        val msgCount = state.messages.size
        val totalItems = msgCount + (if (state.isSending) 1 else 0) + (if (msgCount > 0 || state.isSending) 1 else 0)
        if (totalItems == 0) {
            previousMessageCount = 0
            return@LaunchedEffect
        }

        val targetIndex = totalItems - 1
        val isConversationChanged = state.conversationId != lastScrolledConversationId
        val newestMsg = state.messages.lastOrNull()
        val userJustSent = msgCount > previousMessageCount && newestMsg?.sender == MessageSender.USER

        if (isConversationChanged && msgCount > 0) {
            listState.scrollToItem(targetIndex)
            lastScrolledConversationId = state.conversationId
        } else if (userJustSent || (msgCount > previousMessageCount && isNearBottom) || (state.isSending && isNearBottom)) {
            listState.animateScrollToItem(targetIndex)
        }

        if (state.conversationId != null && msgCount == 0 && !state.isLoadingHistory) {
            lastScrolledConversationId = state.conversationId
        }
        previousMessageCount = msgCount
    }

    // Live recording duration timer
    LaunchedEffect(state.isRecording) {
        if (state.isRecording) {
            var seconds = 0
            while (true) {
                delay(1000)
                seconds += 1
                viewModel.emitEvent(ChatEvent.OnRecordingTick(seconds))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ChatColors.ChatBackground)
            .onGloballyPositioned { coordinates ->
                val rootHeight = coordinates.findRootCoordinates().size.height
                val chatBottom = coordinates.boundsInRoot().bottom.toInt()
                bottomOccupiedByParentPx = (rootHeight - chatBottom).coerceAtLeast(0)
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = imeOverlapDp)
        ) {
            // Shared PisciData Farm Header
            FarmSelectorHeader(
                farms = farms,
                selectedFarmId = selectedFarmId,
                onSelectFarm = { sessionManager.selectFarm(it) }
            )

            // Chat Conversation Header
            ChatHeader(
                conversations = state.conversations,
                selectedConversation = state.selectedConversation,
                selectedConversationId = state.conversationId,
                isLoadingHistory = state.isLoadingHistory,
                isCreatingConversation = state.isCreatingConversation,
                expandedDropdown = expandedDropdown,
                onToggleDropdown = { expandedDropdown = it },
                onReloadConversations = { viewModel.emitEvent(ChatEvent.OnLoadMessages) },
                onSelectConversation = { viewModel.emitEvent(ChatEvent.OnSelectConversation(it)) },
                onOpenNewConversation = { viewModel.emitEvent(ChatEvent.OnOpenNewConversationDialog) }
            )

            // Inline error banner when conversation already has messages
            val activeBannerError = state.sendErrorMessage ?: state.errorMessage
            if (activeBannerError != null && state.messages.isNotEmpty()) {
                ChatErrorBanner(
                    message = activeBannerError,
                    showRetry = state.errorMessage != null,
                    onRetry = { viewModel.emitEvent(ChatEvent.OnRetryLoad) },
                    onDismiss = { viewModel.emitEvent(ChatEvent.OnDismissError) }
                )
            }

            // Messages Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(ChatColors.ChatBackground)
            ) {
                when {
                    state.isLoadingHistory && state.messages.isEmpty() -> {
                        ChatLoadingState(modifier = Modifier.fillMaxSize())
                    }
                    state.errorMessage != null && state.messages.isEmpty() -> {
                        ChatErrorEmptyState(
                            message = state.errorMessage.orEmpty(),
                            onRetry = { viewModel.emitEvent(ChatEvent.OnRetryLoad) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    state.messages.isEmpty() && !state.isSending -> {
                        ChatEmptyState(
                            conversationTitle = state.selectedConversation?.title,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val userBubbleMaxWidth = (maxWidth * 0.78f).coerceAtMost(480.dp)
                            val aiBubbleMaxWidth = (maxWidth * 0.84f).coerceAtMost(540.dp)

                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    start = 14.dp,
                                    end = 14.dp,
                                    top = 12.dp,
                                    bottom = 12.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(0.dp)
                            ) {
                                itemsIndexed(
                                    items = state.messages,
                                    key = { index, msg -> "${index}_${msg.id}" }
                                ) { index, msg ->
                                    val prevMsg = state.messages.getOrNull(index - 1)
                                    val currentDateKey = ChatDateTimeUtils.extractDateKey(msg.rawTimestamp)
                                    val prevDateKey = ChatDateTimeUtils.extractDateKey(prevMsg?.rawTimestamp)
                                    val showDateDivider = currentDateKey != null && currentDateKey != prevDateKey

                                    val isGroupedWithPrevious = !showDateDivider &&
                                        prevMsg != null &&
                                        prevMsg.sender == msg.sender &&
                                        !prevMsg.isConfirmCard &&
                                        !msg.isConfirmCard

                                    val topGap = when {
                                        index == 0 -> 0.dp
                                        isGroupedWithPrevious -> 4.dp
                                        else -> 12.dp
                                    }

                                    Column(modifier = Modifier.padding(top = topGap)) {
                                        if (showDateDivider) {
                                            ChatDateTimeUtils.formatDateDivider(currentDateKey)?.let { label ->
                                                ChatDateDivider(label = label)
                                            }
                                        }
                                        ChatMessageBubble(
                                            message = msg,
                                            isGroupedWithPrevious = isGroupedWithPrevious,
                                            userBubbleMaxWidth = userBubbleMaxWidth,
                                            aiBubbleMaxWidth = aiBubbleMaxWidth,
                                            onConfirmAction = { viewModel.emitEvent(ChatEvent.OnConfirmAction) },
                                            onCorrectAction = {
                                                if (state.inputMessage.isBlank()) {
                                                    viewModel.emitEvent(
                                                        ChatEvent.OnInputChanged("Quiero corregir los datos: ")
                                                    )
                                                }
                                            },
                                            onRetryMessage = { msgId ->
                                                viewModel.emitEvent(ChatEvent.OnRetryMessage(msgId))
                                            },
                                            onRestoreMessageToInput = { msgId ->
                                                viewModel.emitEvent(
                                                    ChatEvent.OnRestoreFailedMessageToInput(msgId)
                                                )
                                            }
                                        )
                                    }
                                }

                                if (state.isSending) {
                                    item(key = "ai_thinking_indicator") {
                                        Spacer(modifier = Modifier.height(10.dp))
                                        AiThinkingBubble()
                                    }
                                }

                                item(key = "bottom_anchor") {
                                    Spacer(modifier = Modifier.height(4.dp))
                                }
                            }
                        }

                        ScrollToBottomFab(
                            visible = !isNearBottom && state.messages.isNotEmpty(),
                            onClick = {
                                val total = listState.layoutInfo.totalItemsCount
                                if (total > 0) {
                                    coroutineScope.launch {
                                        listState.animateScrollToItem(total - 1)
                                    }
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = 14.dp, bottom = 12.dp)
                        )
                    }
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            // Bottom Input Bar (always visible above keyboard)
            ChatInputBar(
                inputMessage = state.inputMessage,
                isSending = state.isSending,
                isRecording = state.isRecording,
                isTranscribing = state.isTranscribing,
                recordSeconds = state.recordSeconds,
                audioRecorder = audioRecorder,
                onInputChanged = { viewModel.emitEvent(ChatEvent.OnInputChanged(it)) },
                onSendText = { viewModel.emitEvent(ChatEvent.OnSendText) },
                onStartRecording = { viewModel.emitEvent(ChatEvent.OnStartRecording) },
                onCancelRecording = { viewModel.emitEvent(ChatEvent.OnCancelRecording) },
                onAudioRecorded = { viewModel.emitEvent(ChatEvent.OnAudioRecorded(it)) }
            )
        }
    }

    if (state.showNewConversationDialog) {
        NewConversationDialog(
            titleInput = state.newConversationTitleInput,
            onTitleChanged = { viewModel.emitEvent(ChatEvent.OnNewConversationTitleChanged(it)) },
            onConfirm = { viewModel.emitEvent(ChatEvent.OnCreateConversation) },
            onDismiss = { viewModel.emitEvent(ChatEvent.OnCloseNewConversationDialog) }
        )
    }
}
