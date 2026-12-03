package ucb.piscidata.chat.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.chat.domain.model.ChatMessageModel
import ucb.piscidata.chat.domain.model.ConversationModel
import ucb.piscidata.chat.domain.model.MessageSender
import ucb.piscidata.chat.domain.model.MessageStatus
import ucb.piscidata.chat.presentation.audio.AudioRecorderController
import ucb.piscidata.chat.presentation.util.ChatDateTimeUtils
import ucb.piscidata.ui.components.MarkdownContent
import ucb.piscidata.ui.components.MicIcon
import ucb.piscidata.ui.components.PisciDataLogo
import ucb.piscidata.ui.components.SendIcon

object ChatColors {
    val DeepWater = Color(0xFF0B2B3B)
    val PrimaryBlue = Color(0xFF1577C8)
    val AudioBlue = Color(0xFF1360A8)
    val Aqua = Color(0xFF4EC5C1)
    val LifeGreen = Color(0xFF19A974)
    val ChatBackground = Color(0xFFF5F8FA)
    val AiBubbleBg = Color(0xFFE8F8F1)
    val AiBubbleBorder = Color(0xFFCBE7D8)
    val SelectorBg = Color(0xFFEFF6FB)
    val SelectorBorder = Color(0xFFCDE3F3)
    val Divider = Color(0xFFDCE8ED)
    val TextPrimary = Color(0xFF16313D)
    val TextMuted = Color(0xFF6B818B)
    val InputBg = Color(0xFFF7FAFC)
    val InputBorder = Color(0xFFCFE0EA)
    val Placeholder = Color(0xFF8FA4AE)
    val ErrorRed = Color(0xFFD32F2F)
    val ErrorBg = Color(0xFFFFEBEE)
    val ErrorBorder = Color(0xFFFFCDD2)
}

@Composable
fun ChatHeader(
    conversations: List<ConversationModel>,
    selectedConversation: ConversationModel?,
    selectedConversationId: Int?,
    isLoadingHistory: Boolean,
    isCreatingConversation: Boolean,
    expandedDropdown: Boolean,
    onToggleDropdown: (Boolean) -> Unit,
    onReloadConversations: () -> Unit,
    onSelectConversation: (Int) -> Unit,
    onOpenNewConversation: () -> Unit
) {
    Surface(
        color = Color.White,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Asistente IA",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChatColors.DeepWater,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitle = when {
                            isCreatingConversation -> "Creando conversación..."
                            isLoadingHistory -> "Actualizando historial..."
                            conversations.isNotEmpty() -> "${conversations.size} ${if (conversations.size == 1) "conversación" else "conversaciones"}"
                            else -> "Consultas inteligentes de tu granja"
                        }
                        Text(
                            text = subtitle,
                            fontSize = 11.5.sp,
                            color = ChatColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onReloadConversations,
                            enabled = !isLoadingHistory && !isCreatingConversation,
                            modifier = Modifier.size(36.dp)
                        ) {
                            RefreshIcon(
                                color = if (isLoadingHistory) ChatColors.Placeholder else ChatColors.PrimaryBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Button(
                            onClick = onOpenNewConversation,
                            enabled = !isCreatingConversation,
                            colors = ButtonDefaults.buttonColors(containerColor = ChatColors.PrimaryBlue),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text(
                                text = "+ Nueva",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        onClick = {
                            if (conversations.isEmpty() && !isLoadingHistory) {
                                onReloadConversations()
                            }
                            onToggleDropdown(true)
                        },
                        color = ChatColors.SelectorBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ChatColors.SelectorBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (selectedConversation != null) ChatColors.LifeGreen
                                            else ChatColors.Placeholder
                                        )
                                )
                                Text(
                                    text = selectedConversation?.title ?: "Seleccionar conversación...",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = ChatColors.PrimaryBlue,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (expandedDropdown) "▴" else "▾",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChatColors.PrimaryBlue
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { onToggleDropdown(false) },
                        modifier = Modifier
                            .background(Color.White)
                            .widthIn(min = 240.dp, max = 340.dp)
                            .heightIn(max = 320.dp)
                    ) {
                        if (conversations.isEmpty()) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = if (isLoadingHistory) "Cargando conversaciones..." else "Recargar conversaciones",
                                        fontSize = 13.sp,
                                        color = ChatColors.TextMuted
                                    )
                                },
                                onClick = {
                                    onToggleDropdown(false)
                                    onReloadConversations()
                                }
                            )
                        } else {
                            conversations.forEach { conv ->
                                val isSelected = conv.id == selectedConversationId
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = conv.title,
                                                fontSize = 13.5.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) ChatColors.PrimaryBlue else ChatColors.DeepWater,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (isSelected) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = "✓",
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = ChatColors.PrimaryBlue
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        onToggleDropdown(false)
                                        onSelectConversation(conv.id)
                                    }
                                )
                            }
                        }
                    }
                }
            }
            HorizontalDivider(color = ChatColors.Divider, thickness = 1.dp)
        }
    }
}

@Composable
fun ChatDateDivider(label: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = Color(0xFFE5EEF4),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ChatColors.TextMuted,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun ChatMessageBubble(
    message: ChatMessageModel,
    isGroupedWithPrevious: Boolean,
    userBubbleMaxWidth: Dp,
    aiBubbleMaxWidth: Dp,
    onConfirmAction: () -> Unit,
    onCorrectAction: () -> Unit,
    onRetryMessage: (String) -> Unit,
    onRestoreMessageToInput: (String) -> Unit
) {
    val timeLabel = ChatDateTimeUtils.formatTimeHHmm(message.rawTimestamp)

    when (message.sender) {
        MessageSender.IA -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                if (!isGroupedWithPrevious) {
                    PisciDataLogo(
                        darkTheme = true,
                        modifier = Modifier.size(32.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.width(32.dp))
                }

                if (message.isConfirmCard) {
                    ConfirmActionBubble(
                        maxWidth = aiBubbleMaxWidth,
                        onConfirmAction = onConfirmAction,
                        onCorrectAction = onCorrectAction
                    )
                } else {
                    val bubbleShape = RoundedCornerShape(
                        topStart = if (isGroupedWithPrevious) 16.dp else 4.dp,
                        topEnd = 18.dp,
                        bottomEnd = 18.dp,
                        bottomStart = 18.dp
                    )
                    Surface(
                        color = ChatColors.AiBubbleBg,
                        shape = bubbleShape,
                        border = BorderStroke(1.dp, ChatColors.AiBubbleBorder),
                        modifier = Modifier
                            .widthIn(min = 64.dp, max = aiBubbleMaxWidth)
                            .wrapContentWidth(Alignment.Start)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 13.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SelectionContainer {
                                CompositionLocalProvider(LocalContentColor provides ChatColors.TextPrimary) {
                                    MarkdownContent(
                                        content = message.text.orEmpty(),
                                        modifier = Modifier.wrapContentWidth()
                                    )
                                }
                            }
                            if (timeLabel != null) {
                                Text(
                                    text = timeLabel,
                                    fontSize = 10.5.sp,
                                    color = Color(0xFF5B7B6E),
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }
            }
        }

        MessageSender.USER -> {
            val isFailed = message.status == MessageStatus.FAILED
            val bubbleShape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = if (isGroupedWithPrevious) 18.dp else 4.dp,
                bottomEnd = 18.dp,
                bottomStart = 18.dp
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                Surface(
                    color = if (isFailed) Color(0xFFB71C1C) else ChatColors.PrimaryBlue,
                    shape = bubbleShape,
                    modifier = Modifier
                        .widthIn(min = 56.dp, max = userBubbleMaxWidth)
                        .wrapContentWidth(Alignment.End)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SelectionContainer {
                            Text(
                                text = message.text.orEmpty(),
                                fontSize = 14.5.sp,
                                lineHeight = 20.sp,
                                color = Color.White,
                                softWrap = true
                            )
                        }
                        Row(
                            modifier = Modifier.align(Alignment.End),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (timeLabel != null) {
                                Text(
                                    text = timeLabel,
                                    fontSize = 10.5.sp,
                                    color = Color.White.copy(alpha = 0.8f)
                                )
                            }
                            val statusText = when (message.status) {
                                MessageStatus.SENDING -> "Enviando..."
                                MessageStatus.SENT -> "✓"
                                MessageStatus.FAILED -> "No enviado"
                            }
                            Text(
                                text = statusText,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                if (isFailed) {
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Reintentar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ChatColors.PrimaryBlue,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onRetryMessage(message.id) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                        Text(
                            text = "Editar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ChatColors.TextMuted,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onRestoreMessageToInput(message.id) }
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        MessageSender.AUDIO -> {
            val bubbleShape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = if (isGroupedWithPrevious) 18.dp else 4.dp,
                bottomEnd = 18.dp,
                bottomStart = 18.dp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    color = ChatColors.AudioBlue,
                    shape = bubbleShape,
                    modifier = Modifier.widthIn(max = userBubbleMaxWidth)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MicIcon(color = Color.White, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Audio (${message.durationSeconds ?: 0}s)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        )
                        if (timeLabel != null) {
                            Text(
                                text = timeLabel,
                                fontSize = 10.5.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmActionBubble(
    maxWidth: Dp,
    onConfirmAction: () -> Unit,
    onCorrectAction: () -> Unit
) {
    Surface(
        color = ChatColors.AiBubbleBg,
        shape = RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp),
        border = BorderStroke(1.dp, ChatColors.AiBubbleBorder),
        modifier = Modifier.widthIn(max = maxWidth)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "He identificado los siguientes datos:",
                fontSize = 13.5.sp,
                color = ChatColors.TextPrimary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(color = Color(0xFFE8F4FC), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = "Estanque: 3",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ChatColors.PrimaryBlue
                    )
                }
                Surface(color = Color(0xFFDFF4EA), shape = RoundedCornerShape(6.dp)) {
                    Text(
                        text = "Especie: Tilapia",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ChatColors.LifeGreen
                    )
                }
            }
            Text(
                text = "¿Confirmas que deseas crear este ciclo productivo?",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = ChatColors.TextPrimary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onConfirmAction,
                    colors = ButtonDefaults.buttonColors(containerColor = ChatColors.LifeGreen),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("Confirmar", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
                OutlinedButton(
                    onClick = onCorrectAction,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("Corregir", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = ChatColors.TextMuted)
                }
            }
        }
    }
}

@Composable
fun AiThinkingBubble() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PisciDataLogo(darkTheme = true, modifier = Modifier.size(32.dp))
        Surface(
            color = ChatColors.AiBubbleBg,
            shape = RoundedCornerShape(4.dp, 18.dp, 18.dp, 18.dp),
            border = BorderStroke(1.dp, ChatColors.AiBubbleBorder)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = ChatColors.PrimaryBlue
                )
                Text(
                    text = "PisciData está pensando...",
                    fontSize = 13.sp,
                    color = ChatColors.TextPrimary
                )
            }
        }
    }
}

@Composable
fun ChatEmptyState(
    conversationTitle: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        PisciDataLogo(
            darkTheme = true,
            modifier = Modifier.size(54.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "¡Hola! Soy tu asistente PisciData",
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = ChatColors.DeepWater,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (!conversationTitle.isNullOrBlank()) {
                "Conversación \"$conversationTitle\" lista. Pregúntame sobre estanques, ciclos productivos, alimentación o calidad del agua."
            } else {
                "Pregúntame sobre estanques, ciclos productivos, alimentación o calidad del agua de tu piscigranja."
            },
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            color = ChatColors.TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 360.dp)
        )
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            color = ChatColors.SelectorBg,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ChatColors.SelectorBorder)
        ) {
            Text(
                text = "Escribe un mensaje o mantén presionado el micrófono para hablar",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ChatColors.PrimaryBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun ChatLoadingState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(28.dp),
            strokeWidth = 2.5.dp,
            color = ChatColors.PrimaryBlue
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Cargando mensajes...",
            fontSize = 13.5.sp,
            color = ChatColors.TextMuted
        )
    }
}

@Composable
fun ChatErrorEmptyState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            color = ChatColors.ErrorBg,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ChatColors.ErrorBorder),
            modifier = Modifier.widthIn(max = 360.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "No pudimos cargar el chat",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChatColors.ErrorRed,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = message,
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = ChatColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(containerColor = ChatColors.PrimaryBlue),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Reintentar", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun ChatErrorBanner(
    message: String,
    showRetry: Boolean,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = ChatColors.ErrorBg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                fontSize = 12.5.sp,
                color = ChatColors.ErrorRed,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showRetry) {
                    TextButton(
                        onClick = onRetry,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        modifier = Modifier.height(30.dp)
                    ) {
                        Text(
                            text = "Reintentar",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChatColors.PrimaryBlue
                        )
                    }
                }
                TextButton(
                    onClick = onDismiss,
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    Text(
                        text = "✕",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChatColors.TextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun ScrollToBottomFab(
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(180)),
        exit = fadeOut(animationSpec = tween(150)),
        modifier = modifier
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 4.dp,
            border = BorderStroke(1.dp, ChatColors.Divider),
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                DownArrowIcon(
                    color = ChatColors.PrimaryBlue,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun ChatInputBar(
    inputMessage: String,
    isSending: Boolean,
    isRecording: Boolean,
    isTranscribing: Boolean,
    recordSeconds: Int,
    audioRecorder: AudioRecorderController,
    onInputChanged: (String) -> Unit,
    onSendText: () -> Unit,
    onStartRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onAudioRecorded: (ByteArray) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        if (isRecording || isTranscribing) {
            Surface(
                color = if (isRecording) ChatColors.ErrorBg else ChatColors.SelectorBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isTranscribing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = ChatColors.PrimaryBlue
                        )
                        Text(
                            text = "Transcribiendo con Whisper...",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ChatColors.PrimaryBlue
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ChatColors.ErrorRed)
                        )
                        Text(
                            text = "Grabando ${ChatDateTimeUtils.formatRecordingDuration(recordSeconds)} · suelta para enviar",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ChatColors.ErrorRed
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = Color.White,
            shadowElevation = 6.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = ChatColors.Divider, thickness = 1.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputMessage,
                        onValueChange = onInputChanged,
                        modifier = Modifier.weight(1f),
                        placeholder = {
                            Text(
                                text = "Escribe un mensaje...",
                                fontSize = 14.5.sp,
                                color = ChatColors.Placeholder
                            )
                        },
                        textStyle = TextStyle(
                            fontSize = 14.5.sp,
                            lineHeight = 20.sp,
                            color = ChatColors.DeepWater
                        ),
                        shape = RoundedCornerShape(24.dp),
                        minLines = 1,
                        maxLines = 5,
                        singleLine = false,
                        enabled = !isTranscribing,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            autoCorrectEnabled = true,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Default
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ChatColors.PrimaryBlue,
                            unfocusedBorderColor = ChatColors.InputBorder,
                            disabledBorderColor = ChatColors.Divider,
                            focusedContainerColor = ChatColors.InputBg,
                            unfocusedContainerColor = ChatColors.InputBg,
                            disabledContainerColor = Color(0xFFF1F5F8),
                            cursorColor = ChatColors.PrimaryBlue
                        )
                    )

                    val showMic = inputMessage.isBlank() && !isSending
                    if (showMic) {
                        val pulseTransition = rememberInfiniteTransition(label = "MicPulse")
                        val micScale by pulseTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = if (isRecording) 1.15f else 1f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(550),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "MicScale"
                        )
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .scale(micScale)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isRecording -> ChatColors.ErrorRed
                                        isTranscribing -> Color(0xFFECEFF1)
                                        else -> Color(0xFFE3F2FD)
                                    }
                                )
                                .pointerInput(isSending, isTranscribing) {
                                    if (isSending || isTranscribing) return@pointerInput
                                    detectTapGestures(
                                        onPress = {
                                            onStartRecording()
                                            audioRecorder.startRecording(
                                                onError = { onCancelRecording() }
                                            )
                                            val released = tryAwaitRelease()
                                            if (released) {
                                                audioRecorder.stopRecording(
                                                    onAudioReady = { wavBytes ->
                                                        onAudioRecorded(wavBytes)
                                                    },
                                                    onError = { onCancelRecording() }
                                                )
                                            } else {
                                                audioRecorder.cancelRecording()
                                                onCancelRecording()
                                            }
                                        }
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isTranscribing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = ChatColors.PrimaryBlue
                                )
                            } else {
                                MicIcon(if (isRecording) Color.White else ChatColors.PrimaryBlue)
                            }
                        }
                    } else {
                        val canSend = inputMessage.isNotBlank() && !isSending && !isTranscribing
                        IconButton(
                            onClick = onSendText,
                            enabled = canSend,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(
                                    if (canSend) ChatColors.PrimaryBlue else Color(0xFFB7C9D3),
                                    CircleShape
                                )
                        ) {
                            if (isSending) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.2.dp,
                                    color = Color.White
                                )
                            } else {
                                SendIcon(Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NewConversationDialog(
    titleInput: String,
    onTitleChanged: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Nueva Conversación",
                fontWeight = FontWeight.Bold,
                color = ChatColors.DeepWater
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ingresa el título para la nueva conversación:",
                    fontSize = 13.5.sp,
                    color = ChatColors.TextPrimary
                )
                OutlinedTextField(
                    value = titleInput,
                    onValueChange = onTitleChanged,
                    placeholder = { Text("Ej. Manejo de Estanque 3") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { onConfirm() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = ChatColors.PrimaryBlue),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Crear", color = Color.White)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Cancelar", color = ChatColors.TextMuted)
            }
        }
    )
}

@Composable
private fun RefreshIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 1.9.dp.toPx()
        drawArc(
            color = color,
            startAngle = 35f,
            sweepAngle = 285f,
            useCenter = false,
            topLeft = Offset(w * 0.14f, h * 0.14f),
            size = Size(w * 0.72f, h * 0.72f),
            style = Stroke(width = stroke, cap = StrokeCap.Round)
        )
        val arrowPath = Path().apply {
            moveTo(w * 0.68f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.24f)
            lineTo(w * 0.70f, h * 0.36f)
        }
        drawPath(arrowPath, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
}

@Composable
private fun DownArrowIcon(color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = 2.dp.toPx()
        drawLine(
            color = color,
            start = Offset(w * 0.5f, h * 0.2f),
            end = Offset(w * 0.5f, h * 0.78f),
            strokeWidth = stroke,
            cap = StrokeCap.Round
        )
        val path = Path().apply {
            moveTo(w * 0.25f, h * 0.55f)
            lineTo(w * 0.5f, h * 0.8f)
            lineTo(w * 0.75f, h * 0.55f)
        }
        drawPath(path, color, style = Stroke(width = stroke, cap = StrokeCap.Round))
    }
}
