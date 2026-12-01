package ucb.piscidata.profile.presentation.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import ucb.piscidata.profile.presentation.viewmodel.ProfileEvent
import ucb.piscidata.profile.presentation.viewmodel.ProfileViewModel
import ucb.piscidata.session.SessionManager
import ucb.piscidata.ui.components.FarmSelectorHeader

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = koinViewModel(),
    sessionManager: SessionManager = koinInject(),
    onLogout: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    val farms by sessionManager.farms.collectAsState()
    val selectedFarmId by sessionManager.selectedFarmId.collectAsState()
    val savedBiometricsDays by sessionManager.biometricsIntervalDays.collectAsState()
    val savedWaterHours by sessionManager.waterMeasurementIntervalHours.collectAsState()

    var showPasswordDialog by remember { mutableStateOf(false) }
    var showNotificationsDialog by remember { mutableStateOf(false) }

    var editingIntervals by remember { mutableStateOf(false) }
    var biometricsDaysInput by remember(savedBiometricsDays) { mutableStateOf(savedBiometricsDays.toString()) }
    var waterHoursInput by remember(savedWaterHours) { mutableStateOf(savedWaterHours.toString()) }
    var intervalsMessage by remember { mutableStateOf<String?>(null) }
    var intervalsError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.emitEvent(ProfileEvent.LoadProfile(1))
    }

    val selectedFarm = farms.find { it.id == selectedFarmId }
    val farmName = selectedFarm?.name ?: "Piscigranja El Manantial"
    val fullName = if (state.firstName.isNotBlank()) "${state.firstName} ${state.lastName}" else "Carlos Mendoza"
    val userRole = state.role.ifBlank { "Administrador" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8FA))
    ) {
        FarmSelectorHeader(
            farms = farms,
            selectedFarmId = selectedFarmId,
            onSelectFarm = { sessionManager.selectFarm(it) }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // User Header Profile Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(72.dp),
                        shape = CircleShape,
                        color = Color(0xFF1577C8)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            val initials = if (state.firstName.isNotBlank() && state.lastName.isNotBlank()) {
                                "${state.firstName.first()}${state.lastName.first()}"
                            } else {
                                "CM"
                            }
                            Text(
                                initials.uppercase(),
                                color = Color.White,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = fullName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0B2B3B)
                    )

                    Text(
                        text = userRole,
                        fontSize = 12.sp,
                        color = Color(0xFF6B818B)
                    )

                    Surface(
                        color = Color(0xFFE8F4FC),
                        shape = RoundedCornerShape(20.dp)
                    ) {
                        Text(
                            text = "$userRole - Piscidata",
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1577C8)
                        )
                    }
                }
            }

            // Personal Data Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Datos personales",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0B2B3B)
                        )
                        TextButton(onClick = { viewModel.emitEvent(ProfileEvent.ToggleEditMode) }) {
                            Text(
                                text = if (state.editMode) "Cancelar" else "Editar",
                                color = Color(0xFF1577C8),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    if (state.isLoading) {
                        Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = Color(0xFF1577C8))
                        }
                    } else if (state.editMode) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = state.firstName,
                                onValueChange = { viewModel.emitEvent(ProfileEvent.UpdateFirstName(it)) },
                                label = { Text("Nombre") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = state.lastName,
                                onValueChange = { viewModel.emitEvent(ProfileEvent.UpdateLastName(it)) },
                                label = { Text("Apellido") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = state.phone,
                                onValueChange = { viewModel.emitEvent(ProfileEvent.UpdatePhone(it)) },
                                label = { Text("Número de celular") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            Button(
                                onClick = { viewModel.emitEvent(ProfileEvent.SaveProfile) },
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF19A974))
                            ) {
                                Text("Guardar cambios", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProfileInfoRow("Nombre completo", fullName)
                            HorizontalDivider(color = Color(0xFFF0F4F7))
                            ProfileInfoRow("Número de celular", state.phone.ifBlank { "76424237" })
                            HorizontalDivider(color = Color(0xFFF0F4F7))
                            ProfileInfoRow("Cargo", userRole)
                            HorizontalDivider(color = Color(0xFFF0F4F7))
                            ProfileInfoRow("Granja asignada", farmName)
                        }
                    }

                    if (state.error != null) {
                        Text(state.error!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                    if (state.successMessage != null) {
                        Text(state.successMessage!!, color = Color(0xFF19A974), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Monitoring Intervals Settings Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Frecuencia de monitoreo",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0B2B3B)
                        )
                        TextButton(onClick = {
                            if (editingIntervals) {
                                biometricsDaysInput = savedBiometricsDays.toString()
                                waterHoursInput = savedWaterHours.toString()
                                editingIntervals = false
                                intervalsError = null
                            } else {
                                editingIntervals = true
                                intervalsMessage = null
                                intervalsError = null
                            }
                        }) {
                            Text(
                                text = if (editingIntervals) "Cancelar" else "Editar",
                                color = Color(0xFF1577C8),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    if (editingIntervals) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = biometricsDaysInput,
                                onValueChange = {
                                    biometricsDaysInput = it.filter { ch -> ch.isDigit() }
                                    intervalsError = null
                                },
                                label = { Text("Tiempo entre biometrías (días)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            OutlinedTextField(
                                value = waterHoursInput,
                                onValueChange = {
                                    waterHoursInput = it.filter { ch -> ch.isDigit() }
                                    intervalsError = null
                                },
                                label = { Text("Tiempo entre mediciones de agua (horas)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    val bioDays = biometricsDaysInput.toIntOrNull()
                                    val waterHours = waterHoursInput.toIntOrNull()
                                    when {
                                        bioDays == null || bioDays <= 0 ->
                                            intervalsError = "Ingresa un número válido de días para biometrías (> 0)."
                                        waterHours == null || waterHours <= 0 ->
                                            intervalsError = "Ingresa un número válido de horas para mediciones de agua (> 0)."
                                        else -> {
                                            sessionManager.setBiometricsIntervalDays(bioDays)
                                            sessionManager.setWaterMeasurementIntervalHours(waterHours)
                                            editingIntervals = false
                                            intervalsError = null
                                            intervalsMessage = "Configuración guardada correctamente."
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().height(46.dp),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF19A974))
                            ) {
                                Text("Guardar configuración", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            ProfileInfoRow("Tiempo entre biometrías", "$savedBiometricsDays días")
                            HorizontalDivider(color = Color(0xFFF0F4F7))
                            ProfileInfoRow("Tiempo entre mediciones de agua", "$savedWaterHours horas")
                        }
                    }

                    if (intervalsError != null) {
                        Text(intervalsError!!, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                    }
                    if (intervalsMessage != null) {
                        Text(intervalsMessage!!, color = Color(0xFF19A974), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Account Options Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Cuenta",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0B2B3B)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        AccountOptionRow(title = "Cambiar contraseña") {
                            showPasswordDialog = true
                        }
                        HorizontalDivider(color = Color(0xFFF0F4F7))
                        AccountOptionRow(title = "Notificaciones") {
                            showNotificationsDialog = true
                        }
                    }
                }
            }

            // Logout Button Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEEEE)),
                shape = RoundedCornerShape(14.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onLogout)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cerrar sesión",
                        color = Color(0xFFE05A5A),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            // App Version Footer
            Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Piscidata v1.0.0 - (c) 2026 Gestión acuícola inteligente",
                    fontSize = 11.sp,
                    color = Color(0xFF91A5AD)
                )
            }
        }
    }

    // Password Dialog
    if (showPasswordDialog) {
        AlertDialog(
            onDismissRequest = { showPasswordDialog = false },
            title = { Text("Cambiar contraseña") },
            text = { Text("Funcionalidad de cambio de contraseña disponible próximamente.") },
            confirmButton = {
                Button(onClick = { showPasswordDialog = false }) {
                    Text("Aceptar")
                }
            }
        )
    }

    // Notifications Dialog
    if (showNotificationsDialog) {
        AlertDialog(
            onDismissRequest = { showNotificationsDialog = false },
            title = { Text("Notificaciones") },
            text = { Text("Las notificaciones push para alertas de calidad de agua y tareas están activadas.") },
            confirmButton = {
                Button(onClick = { showNotificationsDialog = false }) {
                    Text("Aceptar")
                }
            }
        )
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, fontSize = 13.sp, color = Color(0xFF6B818B))
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0B2B3B))
    }
}

@Composable
private fun AccountOptionRow(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0B2B3B))
        Text(text = "›", fontSize = 18.sp, color = Color(0xFF91A5AD), fontWeight = FontWeight.Bold)
    }
}
