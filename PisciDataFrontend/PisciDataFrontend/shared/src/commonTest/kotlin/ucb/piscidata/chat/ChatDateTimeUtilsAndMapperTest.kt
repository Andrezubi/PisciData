package ucb.piscidata.chat

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import ucb.piscidata.chat.data.dto.AiConversationDto
import ucb.piscidata.chat.data.dto.AiMessageDto
import ucb.piscidata.chat.data.mapper.toDomain
import ucb.piscidata.chat.domain.model.MessageSender
import ucb.piscidata.chat.domain.model.MessageStatus
import ucb.piscidata.chat.presentation.util.ChatDateTimeUtils

class ChatDateTimeUtilsAndMapperTest {

    @Test
    fun extractDateKey_validIso_returnsDatePart() {
        assertEquals("2026-12-03", ChatDateTimeUtils.extractDateKey("2026-12-03T18:25:10.123456Z"))
        assertEquals("2026-01-09", ChatDateTimeUtils.extractDateKey("2026-01-09 07:05:00"))
    }

    @Test
    fun extractDateKey_invalidOrNull_returnsNull() {
        assertNull(ChatDateTimeUtils.extractDateKey(null))
        assertNull(ChatDateTimeUtils.extractDateKey(""))
        assertNull(ChatDateTimeUtils.extractDateKey("invalid-date"))
        assertNull(ChatDateTimeUtils.extractDateKey("2026-13-01T10:00:00"))
    }

    @Test
    fun formatDateDivider_validDateKey_returnsSpanishLabel() {
        assertEquals("3 dic 2026", ChatDateTimeUtils.formatDateDivider("2026-12-03"))
        assertEquals("15 ene 2026", ChatDateTimeUtils.formatDateDivider("2026-01-15"))
    }

    @Test
    fun formatTimeHHmm_validIso_returnsHourMinute() {
        assertEquals("18:25", ChatDateTimeUtils.formatTimeHHmm("2026-12-03T18:25:10.123Z"))
        assertEquals("07:05", ChatDateTimeUtils.formatTimeHHmm("2026-12-03 07:05:00"))
    }

    @Test
    fun formatTimeHHmm_invalid_returnsNull() {
        assertNull(ChatDateTimeUtils.formatTimeHHmm(null))
        assertNull(ChatDateTimeUtils.formatTimeHHmm("2026-12-03"))
        assertNull(ChatDateTimeUtils.formatTimeHHmm("2026-12-03T25:99:00"))
    }

    @Test
    fun formatRecordingDuration_formatsMinutesAndSeconds() {
        assertEquals("00:00", ChatDateTimeUtils.formatRecordingDuration(0))
        assertEquals("00:05", ChatDateTimeUtils.formatRecordingDuration(5))
        assertEquals("01:23", ChatDateTimeUtils.formatRecordingDuration(83))
    }

    @Test
    fun mapper_preservesMessageDateAndSender() {
        val userDto = AiMessageDto(
            id = 42,
            aiconversationId = 7,
            role = "user",
            content = "Hola PisciData",
            messageDate = "2026-12-03T14:25:10Z"
        )
        val userDomain = userDto.toDomain()
        assertEquals("42", userDomain.id)
        assertEquals(MessageSender.USER, userDomain.sender)
        assertEquals("Hola PisciData", userDomain.text)
        assertEquals("2026-12-03T14:25:10Z", userDomain.rawTimestamp)
        assertEquals(MessageStatus.SENT, userDomain.status)

        val aiDto = AiMessageDto(
            id = 43,
            aiconversationId = 7,
            role = "assistant",
            content = "Respuesta IA",
            messageDate = "2026-12-03T14:25:12Z"
        )
        val aiDomain = aiDto.toDomain()
        assertEquals(MessageSender.IA, aiDomain.sender)
        assertEquals("2026-12-03T14:25:12Z", aiDomain.rawTimestamp)
    }

    @Test
    fun conversationMapper_usesFallbackTitleWhenNull() {
        val dto = AiConversationDto(id = 9, title = null, startDate = "2026-12-03T10:00:00Z")
        val domain = dto.toDomain()
        assertEquals(9, domain.id)
        assertEquals("Conversación 9", domain.title)
        assertEquals("2026-12-03T10:00:00Z", domain.createdAt)
    }
}
