package ucb.piscidata.chat.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.ktor.util.date.getTimeMillis
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.EmptyCoroutineContext
import ucb.piscidata.chat.domain.model.ChatMessageModel
import ucb.piscidata.chat.domain.model.MessageSender
import ucb.piscidata.chat.domain.model.MessageStatus
import ucb.piscidata.chat.domain.repository.ChatRepository

class ChatViewModel(
    private val chatRepository: ChatRepository
) : ViewModel() {

    companion object {
        internal var dispatcherOverride: CoroutineDispatcher? = null
    }

    private val _state = MutableStateFlow(ChatState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<ChatEffect>()
    val effect = _effect.asSharedFlow()

    private var activeLoadJob: Job? = null
    private var localIdCounter: Long = 0L

    private fun launchChat(block: suspend () -> Unit): Job {
        val context = dispatcherOverride ?: EmptyCoroutineContext
        return viewModelScope.launch(context) { block() }
    }

    init {
        loadConversationsAndMessages()
    }

    fun emitEvent(event: ChatEvent) {
        when (event) {
            ChatEvent.OnLoadMessages -> loadConversationsAndMessages()
            ChatEvent.OnRetryLoad -> retryLoad()
            is ChatEvent.OnSelectConversation -> selectConversation(event.conversationId)
            ChatEvent.OnOpenNewConversationDialog -> _state.update {
                it.copy(showNewConversationDialog = true, newConversationTitleInput = "")
            }
            ChatEvent.OnCloseNewConversationDialog -> _state.update {
                it.copy(showNewConversationDialog = false)
            }
            is ChatEvent.OnNewConversationTitleChanged -> _state.update {
                it.copy(newConversationTitleInput = event.title)
            }
            ChatEvent.OnCreateConversation -> createNewConversation()
            is ChatEvent.OnInputChanged -> _state.update {
                it.copy(inputMessage = event.text, sendErrorMessage = null)
            }
            ChatEvent.OnSendText -> sendMessage()
            is ChatEvent.OnRetryMessage -> retryFailedMessage(event.messageId)
            is ChatEvent.OnRestoreFailedMessageToInput -> restoreFailedMessageToInput(event.messageId)
            ChatEvent.OnDismissError -> _state.update {
                it.copy(errorMessage = null, sendErrorMessage = null)
            }
            ChatEvent.OnStartRecording -> _state.update {
                it.copy(isRecording = true, recordSeconds = 0)
            }
            is ChatEvent.OnRecordingTick -> _state.update {
                it.copy(recordSeconds = event.seconds)
            }
            ChatEvent.OnCancelRecording -> _state.update {
                it.copy(isRecording = false, recordSeconds = 0)
            }
            is ChatEvent.OnAudioRecorded -> handleAudioRecorded(event.audioBytes)
            ChatEvent.OnConfirmAction -> confirmAction()
        }
    }

    private fun nextLocalId(prefix: String): String {
        localIdCounter += 1L
        return "${prefix}_${localIdCounter}_${getTimeMillis()}"
    }

    private fun normalizeMessages(msgs: List<ChatMessageModel>): List<ChatMessageModel> {
        val seenIds = HashSet<String>(msgs.size)
        return msgs.mapIndexed { index, msg ->
            val candidate = msg.id.ifBlank { "msg_$index" }
            val uniqueId = if (seenIds.add(candidate)) {
                candidate
            } else {
                "${candidate}_$index".also { seenIds.add(it) }
            }
            if (uniqueId == msg.id) msg else msg.copy(id = uniqueId)
        }
    }

    private fun updateBusyState(
        state: ChatState,
        isLoadingHistory: Boolean = state.isLoadingHistory,
        isSending: Boolean = state.isSending,
        isCreatingConversation: Boolean = state.isCreatingConversation
    ): ChatState {
        return state.copy(
            isLoadingHistory = isLoadingHistory,
            isSending = isSending,
            isCreatingConversation = isCreatingConversation,
            isLoading = isLoadingHistory || isSending || isCreatingConversation
        )
    }

    private fun retryLoad() {
        val convId = _state.value.conversationId
        if (convId != null) {
            loadMessagesForConversation(convId)
        } else {
            loadConversationsAndMessages()
        }
    }

    private fun loadConversationsAndMessages() {
        activeLoadJob?.cancel()
        _state.update {
            updateBusyState(it, isLoadingHistory = true).copy(errorMessage = null)
        }
        activeLoadJob = launchChat {
            val convsResult = chatRepository.getConversations()
            convsResult.onSuccess { convs ->
                if (convs.isEmpty()) {
                    chatRepository.createConversation("Conversación PisciData").onSuccess { newConv ->
                        val updatedConvs = listOf(newConv)
                        _state.update {
                            it.copy(
                                conversations = updatedConvs,
                                selectedConversation = newConv,
                                conversationId = newConv.id
                            )
                        }
                        fetchMessagesForConversation(newConv.id)
                    }.onFailure { err ->
                        val msg = err.message?.takeIf { it.isNotBlank() }
                            ?: "Error al crear conversación inicial"
                        _state.update {
                            updateBusyState(it, isLoadingHistory = false).copy(errorMessage = msg)
                        }
                        _effect.emit(ChatEffect.ShowToast(msg))
                    }
                } else {
                    val currentId = _state.value.conversationId
                    val activeConv = convs.find { it.id == currentId } ?: convs.first()
                    _state.update {
                        it.copy(
                            conversations = convs,
                            selectedConversation = activeConv,
                            conversationId = activeConv.id
                        )
                    }
                    fetchMessagesForConversation(activeConv.id)
                }
            }.onFailure { err ->
                chatRepository.getOrCreateActiveConversation().onSuccess { convId ->
                    chatRepository.getConversations().onSuccess { convs ->
                        val active = convs.find { it.id == convId } ?: convs.firstOrNull()
                        _state.update {
                            it.copy(
                                conversations = convs,
                                selectedConversation = active,
                                conversationId = convId
                            )
                        }
                    }
                    fetchMessagesForConversation(convId)
                }.onFailure { err2 ->
                    val msg = err2.message?.takeIf { it.isNotBlank() }
                        ?: err.message?.takeIf { it.isNotBlank() }
                        ?: "Error al conectar con el chat"
                    _state.update {
                        updateBusyState(it, isLoadingHistory = false).copy(errorMessage = msg)
                    }
                    _effect.emit(ChatEffect.ShowToast(msg))
                }
            }
        }
    }

    private fun selectConversation(conversationId: Int) {
        if (conversationId == _state.value.conversationId &&
            _state.value.messages.isNotEmpty() &&
            _state.value.errorMessage == null
        ) {
            return
        }
        val selected = _state.value.conversations.find { it.id == conversationId }
        _state.update {
            it.copy(
                conversationId = conversationId,
                selectedConversation = selected,
                messages = emptyList(),
                errorMessage = null,
                sendErrorMessage = null
            )
        }
        loadMessagesForConversation(conversationId)
    }

    private fun loadMessagesForConversation(conversationId: Int) {
        activeLoadJob?.cancel()
        _state.update {
            updateBusyState(it, isLoadingHistory = true).copy(errorMessage = null)
        }
        activeLoadJob = launchChat {
            fetchMessagesForConversation(conversationId)
        }
    }

    private suspend fun fetchMessagesForConversation(conversationId: Int) {
        chatRepository.getMessages(conversationId).onSuccess { msgs ->
            if (_state.value.conversationId != conversationId) return
            val normalized = normalizeMessages(msgs)
            _state.update {
                updateBusyState(it, isLoadingHistory = false).copy(
                    messages = normalized,
                    errorMessage = null
                )
            }
        }.onFailure { err ->
            if (_state.value.conversationId != conversationId) return
            val msg = err.message?.takeIf { it.isNotBlank() } ?: "Error al cargar mensajes"
            _state.update {
                updateBusyState(it, isLoadingHistory = false).copy(errorMessage = msg)
            }
            _effect.emit(ChatEffect.ShowToast(msg))
        }
    }

    private fun createNewConversation() {
        if (_state.value.isCreatingConversation) return
        val title = _state.value.newConversationTitleInput.trim()
        val finalTitle = if (title.isEmpty()) "Nueva Conversación" else title
        activeLoadJob?.cancel()
        _state.update {
            updateBusyState(it, isCreatingConversation = true, isLoadingHistory = false).copy(
                showNewConversationDialog = false,
                errorMessage = null,
                sendErrorMessage = null
            )
        }

        launchChat {
            chatRepository.createConversation(finalTitle).onSuccess { newConv ->
                val updatedConvs = listOf(newConv) + _state.value.conversations.filterNot { it.id == newConv.id }
                _state.update {
                    updateBusyState(it, isCreatingConversation = false).copy(
                        conversations = updatedConvs,
                        selectedConversation = newConv,
                        conversationId = newConv.id,
                        messages = emptyList(),
                        newConversationTitleInput = "",
                        errorMessage = null,
                        sendErrorMessage = null
                    )
                }
            }.onFailure { err ->
                val msg = err.message?.takeIf { it.isNotBlank() } ?: "Error al crear conversación"
                _state.update {
                    updateBusyState(it, isCreatingConversation = false)
                }
                _effect.emit(ChatEffect.ShowToast(msg))
            }
        }
    }

    private fun sendMessage() {
        val current = _state.value
        val text = current.inputMessage.trim()
        if (text.isEmpty() || current.isSending || current.isTranscribing || current.isCreatingConversation) {
            return
        }

        val convId = current.conversationId
        if (convId == null) {
            resolveConversationAndSend(text)
            return
        }

        dispatchSendMessage(conversationId = convId, text = text, existingMessageId = null)
    }

    private fun resolveConversationAndSend(text: String) {
        _state.update {
            updateBusyState(it, isSending = true).copy(sendErrorMessage = null)
        }
        launchChat {
            chatRepository.getOrCreateActiveConversation().onSuccess { convId ->
                chatRepository.getConversations().onSuccess { convs ->
                    val active = convs.find { it.id == convId } ?: convs.firstOrNull()
                    _state.update {
                        it.copy(
                            conversations = convs,
                            selectedConversation = active,
                            conversationId = convId
                        )
                    }
                }.onFailure {
                    _state.update { it.copy(conversationId = convId) }
                }
                dispatchSendMessage(conversationId = convId, text = text, existingMessageId = null)
            }.onFailure { err ->
                val errMsg = err.message?.takeIf { it.isNotBlank() }
                    ?: "No se pudo conectar con la conversación. Intenta nuevamente."
                _state.update {
                    updateBusyState(it, isSending = false).copy(sendErrorMessage = errMsg)
                }
                _effect.emit(ChatEffect.ShowToast(errMsg))
            }
        }
    }

    private fun dispatchSendMessage(
        conversationId: Int,
        text: String,
        existingMessageId: String?
    ) {
        val tempId = existingMessageId ?: nextLocalId("user")
        val optimisticMsg = ChatMessageModel(
            id = tempId,
            sender = MessageSender.USER,
            text = text,
            status = MessageStatus.SENDING
        )

        _state.update { current ->
            val updatedMessages = if (existingMessageId != null) {
                current.messages.map {
                    if (it.id == existingMessageId) it.copy(status = MessageStatus.SENDING) else it
                }
            } else {
                current.messages + optimisticMsg
            }
            updateBusyState(current, isSending = true).copy(
                inputMessage = if (existingMessageId == null) "" else current.inputMessage,
                messages = updatedMessages,
                sendErrorMessage = null
            )
        }

        launchChat {
            chatRepository.sendMessage(conversationId, text).onSuccess { aiMsg ->
                val safeAiMsg = if (aiMsg.id.isBlank()) {
                    aiMsg.copy(id = nextLocalId("ai"), status = MessageStatus.SENT)
                } else {
                    aiMsg.copy(status = MessageStatus.SENT)
                }

                _state.update { current ->
                    if (current.conversationId != conversationId) {
                        return@update updateBusyState(current, isSending = false)
                    }
                    val updatedList = current.messages.map { msg ->
                        if (msg.id == tempId) msg.copy(status = MessageStatus.SENT) else msg
                    } + safeAiMsg
                    updateBusyState(current, isSending = false).copy(
                        messages = normalizeMessages(updatedList),
                        sendErrorMessage = null
                    )
                }
            }.onFailure { err ->
                val errMsg = err.message?.takeIf { it.isNotBlank() }
                    ?: "No se pudo enviar el mensaje. Inténtalo de nuevo."
                _state.update { current ->
                    if (current.conversationId != conversationId) {
                        return@update updateBusyState(current, isSending = false)
                    }
                    val isLastMessage = current.messages.lastOrNull()?.id == tempId
                    val canRestoreToInput = existingMessageId == null &&
                        current.inputMessage.isBlank() &&
                        isLastMessage

                    if (canRestoreToInput) {
                        updateBusyState(current, isSending = false).copy(
                            inputMessage = text,
                            messages = current.messages.filterNot { it.id == tempId },
                            sendErrorMessage = errMsg
                        )
                    } else {
                        updateBusyState(current, isSending = false).copy(
                            messages = current.messages.map { msg ->
                                if (msg.id == tempId) msg.copy(status = MessageStatus.FAILED) else msg
                            },
                            sendErrorMessage = errMsg
                        )
                    }
                }
                _effect.emit(ChatEffect.ShowToast(errMsg))
            }
        }
    }

    private fun retryFailedMessage(messageId: String) {
        val current = _state.value
        if (current.isSending || current.isTranscribing) return
        val convId = current.conversationId ?: return
        val failedMsg = current.messages.find { it.id == messageId } ?: return
        val text = failedMsg.text?.trim().orEmpty()
        if (text.isEmpty()) return

        dispatchSendMessage(
            conversationId = convId,
            text = text,
            existingMessageId = messageId
        )
    }

    private fun restoreFailedMessageToInput(messageId: String) {
        _state.update { current ->
            val failedMsg = current.messages.find { it.id == messageId } ?: return@update current
            val restoredText = failedMsg.text.orEmpty()
            val newInput = if (current.inputMessage.isBlank()) restoredText else current.inputMessage
            current.copy(
                inputMessage = newInput,
                messages = current.messages.filterNot { it.id == messageId },
                sendErrorMessage = null
            )
        }
    }

    private fun handleAudioRecorded(audioBytes: ByteArray) {
        _state.update { it.copy(isRecording = false, isTranscribing = true, recordSeconds = 0) }
        viewModelScope.launch {
            _effect.emit(ChatEffect.ShowToast("Transcribiendo audio con Whisper..."))
            chatRepository.transcribeAudio(audioBytes).onSuccess { text ->
                _state.update { it.copy(isTranscribing = false) }
                val cleanText = text.trim()
                if (cleanText.isNotBlank()) {
                    _state.update { it.copy(inputMessage = cleanText) }
                    sendMessage()
                } else {
                    _effect.emit(ChatEffect.ShowToast("No se detectó voz en el audio grabado"))
                }
            }.onFailure { err ->
                _state.update { it.copy(isTranscribing = false) }
                _effect.emit(ChatEffect.ShowToast(err.message ?: "Error al transcribir audio"))
            }
        }
    }

    private fun confirmAction() {
        val current = _state.value
        val convId = current.conversationId ?: return
        if (current.isSending) return

        _state.update { updateBusyState(it, isSending = true).copy(sendErrorMessage = null) }
        viewModelScope.launch {
            _effect.emit(ChatEffect.ShowToast("Confirmando acción con el asistente..."))
            chatRepository.sendMessage(convId, "¡Confirmado! Procede con la acción.").onSuccess { aiMsg ->
                val safeAiMsg = if (aiMsg.id.isBlank()) aiMsg.copy(id = nextLocalId("ai")) else aiMsg
                _state.update { stateNow ->
                    if (stateNow.conversationId != convId) {
                        return@update updateBusyState(stateNow, isSending = false)
                    }
                    updateBusyState(stateNow, isSending = false).copy(
                        messages = normalizeMessages(stateNow.messages + safeAiMsg)
                    )
                }
            }.onFailure { err ->
                val errMsg = err.message?.takeIf { it.isNotBlank() } ?: "Error al confirmar la acción"
                _state.update { updateBusyState(it, isSending = false).copy(sendErrorMessage = errMsg) }
                _effect.emit(ChatEffect.ShowToast(errMsg))
            }
        }
    }
}
