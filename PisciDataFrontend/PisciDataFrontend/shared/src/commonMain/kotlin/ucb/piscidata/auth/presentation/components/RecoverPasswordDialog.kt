package ucb.piscidata.auth.presentation.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.ui.theme.PisciColors

private const val MIN_PASSWORD_LEN = 6

@Composable
fun RecoverPasswordDialog(
    onSubmit: (phone: String, firstName: String, newPassword: String, onDone: (Result<Unit>) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    var phone by remember { mutableStateOf("") }
    var firstName by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var successText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PisciColors.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Recuperar contraseña",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = PisciColors.InkPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Verifica tu teléfono y nombre registrado para definir una nueva contraseña.",
                    fontSize = 12.sp,
                    color = PisciColors.SlateMuted
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it; errorText = null },
                    label = { Text("Número de teléfono *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = firstName,
                    onValueChange = { firstName = it; errorText = null },
                    label = { Text("Tu nombre registrado *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it; errorText = null },
                    label = { Text("Nueva contraseña (mín. 6) *") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                errorText?.let { Text(it, fontSize = 12.sp, color = PisciColors.DangerRed) }
                successText?.let { Text(it, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = PisciColors.SuccessGreen) }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSubmitting,
                onClick = {
                    if (phone.isBlank() || firstName.isBlank()) {
                        errorText = "Completa teléfono y nombre."
                        return@Button
                    }
                    if (newPassword.length < MIN_PASSWORD_LEN) {
                        errorText = "La nueva contraseña debe tener al menos $MIN_PASSWORD_LEN caracteres."
                        return@Button
                    }
                    isSubmitting = true
                    onSubmit(phone.trim(), firstName.trim(), newPassword) { res ->
                        isSubmitting = false
                        res.fold(
                            onSuccess = { successText = "Contraseña actualizada. Ya puedes iniciar sesión." },
                            onFailure = { err -> errorText = err.message ?: "No se pudo actualizar la contraseña." }
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PisciColors.BrandBlue)
            ) {
                Text(if (isSubmitting) "Guardando..." else "Restablecer", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cerrar", color = PisciColors.SlateSecondary) }
        }
    )
}

