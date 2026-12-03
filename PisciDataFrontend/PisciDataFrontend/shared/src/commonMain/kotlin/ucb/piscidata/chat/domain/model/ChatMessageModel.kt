package ucb.piscidata.chat.domain.model

enum class MessageSender {
    IA, USER, AUDIO
}

enum class MessageStatus {
    SENDING, SENT, FAILED
}

data class ChatMessageModel(
    val id: String = "",
    val sender: MessageSender,
    val text: String? = null,
    val durationSeconds: Int? = null,
    val isConfirmCard: Boolean = false,
    val rawTimestamp: String? = null,
    val status: MessageStatus = MessageStatus.SENT
)
