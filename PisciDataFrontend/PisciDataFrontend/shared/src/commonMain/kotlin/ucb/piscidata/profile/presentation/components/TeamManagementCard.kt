package ucb.piscidata.profile.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.profile.data.dto.CreateTeamMemberRequestDto
import ucb.piscidata.profile.data.dto.TeamMemberDto
import ucb.piscidata.ui.theme.PisciColors

private val TEAM_ROLES = listOf("Operador", "Técnico", "Administrador")

@Composable
fun TeamManagementCard(
    members: List<TeamMemberDto>,
    onAddMember: (CreateTeamMemberRequestDto) -> Unit,
    onChangeRole: (userId: Int, role: String) -> Unit,
    onToggleStatus: (userId: Int, isActive: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Surface(
        color = PisciColors.White,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, PisciColors.BorderHairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Equipo, roles y accesos", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                    Text("${members.size} miembro(s) registrados", fontSize = 11.sp, color = PisciColors.SlateMuted)
                }
                TextButton(onClick = { showAddDialog = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) {
                    Text("+ Miembro", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PisciColors.BrandBlue)
                }
            }

            if (members.isEmpty()) {
                Text(
                    text = "Aún no agregaste operadores ni técnicos a tu piscigranja.",
                    fontSize = 12.sp,
                    color = PisciColors.SlateMuted
                )
            } else {
                members.forEach { member ->
                    TeamMemberRow(
                        member = member,
                        onCycleRole = {
                            val nextIdx = (TEAM_ROLES.indexOf(member.role) + 1) % TEAM_ROLES.size
                            onChangeRole(member.id, TEAM_ROLES[nextIdx])
                        },
                        onToggleStatus = { onToggleStatus(member.id, !member.isActive) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddTeamMemberDialog(
            onSubmit = { onAddMember(it); showAddDialog = false },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
private fun TeamMemberRow(member: TeamMemberDto, onCycleRole: () -> Unit, onToggleStatus: () -> Unit) {
    Surface(
        color = PisciColors.CanvasBackground,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, PisciColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${member.firstName} ${member.lastName}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary)
                Text(member.phone, fontSize = 11.sp, color = PisciColors.SlateMuted)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(onClick = onCycleRole, color = PisciColors.InfoSoft, shape = RoundedCornerShape(20.dp)) {
                    Text(
                        text = member.role,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PisciColors.BrandBlue
                    )
                }
                Surface(
                    onClick = onToggleStatus,
                    color = if (member.isActive) PisciColors.SuccessSoft else PisciColors.DangerSoft,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (member.isActive) "Activo" else "Inactivo",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (member.isActive) PisciColors.SuccessGreen else PisciColors.DangerRed
                    )
                }
            }
        }
    }
}

@Composable
private fun AddTeamMemberDialog(onSubmit: (CreateTeamMemberRequestDto) -> Unit, onDismiss: () -> Unit) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("Operador") }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(20.dp),
        title = { Text("Agregar miembro al equipo", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PisciColors.InkPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = firstName, onValueChange = { firstName = it; errorText = null }, label = { Text("Nombre *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = lastName, onValueChange = { lastName = it; errorText = null }, label = { Text("Apellido *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it; errorText = null }, label = { Text("Teléfono *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = password, onValueChange = { password = it; errorText = null }, label = { Text("Contraseña inicial (mín. 6) *") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TEAM_ROLES.forEach { r ->
                        FilterChip(selected = r == role, onClick = { role = r }, label = { Text(r, fontSize = 11.sp) })
                    }
                }
                errorText?.let { Text(it, fontSize = 12.sp, color = PisciColors.DangerRed) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (firstName.isBlank() || lastName.isBlank() || phone.isBlank() || password.length < 6) {
                        errorText = "Completa todos los campos (contraseña mín. 6)."
                        return@Button
                    }
                    onSubmit(CreateTeamMemberRequestDto(firstName.trim(), lastName.trim(), phone.trim(), password, role))
                },
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue)
            ) { Text("Crear", fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar", color = PisciColors.SlateSecondary) } }
    )
}

