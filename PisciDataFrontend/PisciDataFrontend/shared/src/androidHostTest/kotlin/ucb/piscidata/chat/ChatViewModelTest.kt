package ucb.piscidata.chat

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import ucb.piscidata.chat.domain.model.ChatMessageModel
import ucb.piscidata.chat.domain.model.ConversationModel
import ucb.piscidata.chat.domain.model.MessageSender
import ucb.piscidata.chat.domain.model.MessageStatus
import ucb.piscidata.chat.domain.repository.ChatRepository
import ucb.piscidata.chat.presentation.viewmodel.ChatEvent
import ucb.piscidata.chat.presentation.viewmodel.ChatViewModel

private class FakeChatRepository : ChatRepository {
    var conversationsResult: Result<List<ConversationModel>> = Result.success(
        listOf(
            ConversationModel(id = 1, title = "Estanque Principal", createdAt = "2026-12-03T10:00:00Z"),
            ConversationModel(id = 2, title = "Alimentación", createdAt = "2026-12-03T11:00:00Z")
        )
    )
    var messagesByConversation: MutableMap<Int, Result<List<ChatMessageModel>>> = mutableMapOf(
        1 to Result.success(emptyList()),
        2 to Result.success(
            listOf(
                ChatMessageModel(
                    id = "200",
                    sender = MessageSender.IA,
                    text = "Historial de alimentación",
                    rawTimestamp = "2026-12-03T11:05:00Z"
                )
            )
        )
    )
    var sendResult: Result<ChatMessageModel> = Result.success(
        ChatMessageModel(
            id = "100",
            sender = MessageSender.IA,
            text = "Respuesta de prueba",
            rawTimestamp = "2026-12-03T14:30:00Z"
        )
    )
    var pendingSendDeferred: CompletableDeferred<Result<ChatMessageModel>>? = null
    var sendCallCount = 0

    override suspend fun getConversations(): Result<List<ConversationModel>> = conversationsResult

    override suspend fun createConversation(title: String): Result<ConversationModel> {
        val conv = ConversationModel(id = 3, title = title, createdAt = "2026-12-03T14:00:00Z")
        messagesByConversation[3] = Result.success(emptyList())
        return Result.success(conv)
    }

    override suspend fun getOrCreateActiveConversation(): Result<Int> = Result.success(1)

    override suspend fun getMessages(conversationId: Int): Result<List<ChatMessageModel>> {
        return messagesByConversation[conversationId] ?: Result.success(emptyList())
    }

    override suspend fun sendMessage(conversationId: Int, text: String): Result<ChatMessageModel> {
        sendCallCount += 1
        val deferred = pendingSendDeferred
        return if (deferred != null) deferred.await() else sendResult
    }

    override suspend fun transcribeAudio(audioBytes: ByteArray): Result<String> = Result.success("hola")
}

class ChatViewModelTest {

    @BeforeTest
    fun setUp() {
        ChatViewModel.dispatcherOverride = Dispatchers.Unconfined
    }

    @AfterTest
    fun tearDown() {
        ChatViewModel.dispatcherOverride = null
    }

    @Test
    fun emptyConversation_doesNotInjectFakeWelcomeMessage() {
        val repo = FakeChatRepository()
        val vm = ChatViewModel(repo)

        assertFalse(vm.state.value.isLoadingHistory)
        assertEquals(1, vm.state.value.conversationId)
        assertTrue(vm.state.value.messages.isEmpty())
        assertNull(vm.state.value.errorMessage)
    }

    @Test
    fun sendMessage_success_clearsInputAndAppendsUserAndAiMessages() {
        val repo = FakeChatRepository()
        val vm = ChatViewModel(repo)

        vm.emitEvent(ChatEvent.OnInputChanged("  Estado del estanque 1  "))
        vm.emitEvent(ChatEvent.OnSendText)

        assertFalse(vm.state.value.isSending)
        assertEquals("", vm.state.value.inputMessage)
        assertEquals(2, vm.state.value.messages.size)
        assertEquals(MessageSender.USER, vm.state.value.messages[0].sender)
        assertEquals("Estado del estanque 1", vm.state.value.messages[0].text)
        assertEquals(MessageStatus.SENT, vm.state.value.messages[0].status)
        assertEquals(MessageSender.IA, vm.state.value.messages[1].sender)
        assertEquals("Respuesta de prueba", vm.state.value.messages[1].text)
    }

    @Test
    fun sendMessage_failure_preservesInputAndSetsSendError() {
        val repo = FakeChatRepository().apply {
            sendResult = Result.failure(Exception("Sin conexión"))
        }
        val vm = ChatViewModel(repo)

        vm.emitEvent(ChatEvent.OnInputChanged("Mi mensaje importante"))
        vm.emitEvent(ChatEvent.OnSendText)

        assertFalse(vm.state.value.isSending)
        assertEquals("Mi mensaje importante", vm.state.value.inputMessage)
        assertTrue(vm.state.value.messages.isEmpty())
        assertNotNull(vm.state.value.sendErrorMessage)
    }

    @Test
    fun sendMessage_failureWhileUserTypedNewDraft_marksFailedAndAllowsRetry() {
        val deferred = CompletableDeferred<Result<ChatMessageModel>>()
        val repo = FakeChatRepository().apply {
            pendingSendDeferred = deferred
        }
        val vm = ChatViewModel(repo)

        vm.emitEvent(ChatEvent.OnInputChanged("Primer mensaje"))
        vm.emitEvent(ChatEvent.OnSendText)
        assertTrue(vm.state.value.isSending)

        // User starts typing a new message while first is in flight
        vm.emitEvent(ChatEvent.OnInputChanged("Segundo borrador"))
        // Attempted duplicate send should be ignored while isSending
        vm.emitEvent(ChatEvent.OnSendText)
        assertEquals(1, repo.sendCallCount)

        // First send fails
        deferred.complete(Result.failure(Exception("Timeout")))
        assertFalse(vm.state.value.isSending)
        assertEquals("Segundo borrador", vm.state.value.inputMessage)
        assertEquals(1, vm.state.value.messages.size)
        assertEquals(MessageStatus.FAILED, vm.state.value.messages[0].status)

        // Retry succeeds
        repo.pendingSendDeferred = null
        val failedId = vm.state.value.messages[0].id
        vm.emitEvent(ChatEvent.OnRetryMessage(failedId))
        assertEquals(2, repo.sendCallCount)
        assertEquals(2, vm.state.value.messages.size)
        assertEquals(MessageStatus.SENT, vm.state.value.messages[0].status)
    }

    @Test
    fun sendMessage_blankInput_doesNotCallRepository() {
        val repo = FakeChatRepository()
        val vm = ChatViewModel(repo)

        vm.emitEvent(ChatEvent.OnInputChanged("   \n  "))
        vm.emitEvent(ChatEvent.OnSendText)

        assertEquals(0, repo.sendCallCount)
        assertFalse(vm.state.value.isSending)
    }

    @Test
    fun selectConversation_switchesMessagesAndPreservesDraftInput() {
        val repo = FakeChatRepository()
        val vm = ChatViewModel(repo)

        vm.emitEvent(ChatEvent.OnInputChanged("Borrador pendiente"))
        vm.emitEvent(ChatEvent.OnSelectConversation(2))

        assertEquals(2, vm.state.value.conversationId)
        assertEquals("Alimentación", vm.state.value.selectedConversation?.title)
        assertEquals(1, vm.state.value.messages.size)
        assertEquals("Historial de alimentación", vm.state.value.messages[0].text)
        assertEquals("Borrador pendiente", vm.state.value.inputMessage)
    }
}
