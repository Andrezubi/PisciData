package ucb.piscidata.chat.presentation.viewmodel

sealed interface ChatEvent {
    object OnLoadMessages : ChatEvent
    object OnRetryLoad : ChatEvent
    data class OnSelectConversation(val conversationId: Int) : ChatEvent
    object OnOpenNewConversationDialog : ChatEvent
    object OnCloseNewConversationDialog : ChatEvent
    data class OnNewConversationTitleChanged(val title: String) : ChatEvent
    object OnCreateConversation : ChatEvent
    data class OnInputChanged(val text: String) : ChatEvent
    object OnSendText : ChatEvent
    data class OnRetryMessage(val messageId: String) : ChatEvent
    data class OnRestoreFailedMessageToInput(val messageId: String) : ChatEvent
    object OnDismissError : ChatEvent
    object OnStartRecording : ChatEvent
    data class OnRecordingTick(val seconds: Int) : ChatEvent
    object OnCancelRecording : ChatEvent
    data class OnAudioRecorded(val audioBytes: ByteArray) : ChatEvent
    object OnConfirmAction : ChatEvent
}
