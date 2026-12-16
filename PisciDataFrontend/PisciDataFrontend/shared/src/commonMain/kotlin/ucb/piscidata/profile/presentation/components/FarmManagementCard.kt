package ucb.piscidata.profile.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.farm.domain.model.Farm
import ucb.piscidata.ui.components.EditIcon
import ucb.piscidata.ui.theme.PisciColors

@Composable
fun FarmManagementCard(
    farm: Farm,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PisciColors.White,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, PisciColors.BorderHairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = "Piscigranja activa",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PisciColors.SlateMuted
                )
                Text(
                    text = farm.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = PisciColors.InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = listOfNotNull(
                    farm.address?.takeIf { it.isNotBlank() },
                    farm.description?.takeIf { it.isNotBlank() }
                ).joinToString(" · ").ifBlank { "Sin dirección ni descripción registrada" }
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = PisciColors.SlateMuted,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(10.dp))
            Surface(
                onClick = onEditClick,
                color = PisciColors.InfoSoft,
                shape = CircleShape,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    EditIcon(color = PisciColors.BrandBlue, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

