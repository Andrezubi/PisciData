package ucb.piscidata.reports.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.ui.theme.PisciColors

@Composable
internal fun PondFilterRow(
    pondCodes: List<String>,
    selectedPond: String?,
    onSelectPond: (String?) -> Unit
) {
    if (pondCodes.size <= 1) return

    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilterChipPill(
            label = "Todos",
            selected = selectedPond == null,
            onClick = { onSelectPond(null) }
        )
        pondCodes.forEach { code ->
            FilterChipPill(
                label = code,
                selected = selectedPond == code,
                onClick = { onSelectPond(code) }
            )
        }
    }
}

@Composable
private fun FilterChipPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) PisciColors.InfoSoft else PisciColors.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (selected) PisciColors.BrandBlue else PisciColors.BorderHairline)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) PisciColors.BrandBlue else PisciColors.SlateSecondary
        )
    }
}

