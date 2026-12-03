package ucb.piscidata.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.sp
import com.mikepenz.markdown.m3.Markdown
import com.mikepenz.markdown.m3.markdownTypography
import com.mikepenz.markdown.model.rememberMarkdownState
import ucb.piscidata.chat.presentation.components.ChatColors

@Composable
fun MarkdownContent(
    content: String,
    modifier: Modifier = Modifier
) {
    val markdownState = rememberMarkdownState(
        content,
        retainState = true
    )

    val customTypography = markdownTypography(
        text = TextStyle(
            fontSize = 14.5.sp,
            lineHeight = 21.sp,
            color = ChatColors.TextPrimary
        ),
        paragraph = TextStyle(
            fontSize = 14.5.sp,
            lineHeight = 21.sp,
            color = ChatColors.TextPrimary
        ),
        h1 = TextStyle(
            fontSize = 18.sp,
            lineHeight = 24.sp,
            color = ChatColorPrimary
        ),
        h2 = TextStyle(
            fontSize = 16.sp,
            lineHeight = 22.sp,
            color = ChatColorPrimary
        ),
        h3 = TextStyle(
            fontSize = 15.sp,
            lineHeight = 20.sp,
            color = ChatColorPrimary
        ),
        code = TextStyle(
            fontSize = 13.sp,
            color = ChatColors.TextPrimary
        ),
        inlineCode = TextStyle(
            fontSize = 13.sp,
            color = ChatColors.TextPrimary
        )
    )

    Markdown(
        markdownState = markdownState,
        typography = customTypography,
        modifier = modifier
    )
}

private val ChatColorPrimary = Color(0xFF0B2B3B)
