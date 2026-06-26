package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.*
import com.example.ui.viewmodel.MediExpressViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun MainDashboard(
    viewModel: MediExpressViewModel,
    modifier: Modifier = Modifier
) {
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
    val isPoliceAlertActive by viewModel.isPoliceAlertActive.collectAsStateWithLifecycle()
    val isAmbulanceAlertActive by viewModel.isAmbulanceAlertActive.collectAsStateWithLifecycle()
    val alertSender by viewModel.alertSenderRole.collectAsStateWithLifecycle()
    val alertLoc by viewModel.alertLocation.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(key1 = true) {
        viewModel.snackbarMessage.collectLatest { msg ->
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
        }
    }

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            if (!isLoggedIn) {
                // If not logged in, show the startup screen with role selector tabs
                RoleAccessScreen(viewModel)
            } else {
                // If logged in, show the active screen directly WITHOUT the role simulator tabs
                Box(modifier = Modifier.weight(1f)) {
                    when (currentRole) {
                        "Patient" -> PatientScreen(viewModel)
                        "Doctor" -> DoctorScreen(viewModel)
                        "Driver" -> DriverScreen(viewModel)
                        "Pharmacy" -> PharmacyScreen(viewModel)
                    }
                }
            }
        }

        // Global Snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp)
        )

        // Global Emergency Alert Overlays (Police Panic and Ambulance Panic)
        if (isPoliceAlertActive) {
            EmergencyOverlay(
                title = "🚨 ALERTA POLICIAL ACTIVADA",
                sender = alertSender,
                location = alertLoc,
                body = "La señal de pánico ha sido despachada automáticamente a la Policía Metropolitana de Quito (Ecu 911). Un patrullero ha sido enviado a la ubicación indicada.",
                color = MedicalEmergency,
                onDismiss = { viewModel.dismissPoliceAlert() }
            )
        }

        if (isAmbulanceAlertActive) {
            EmergencyOverlay(
                title = "??? EMERGENCIA AMBULANCIA 911",
                sender = alertSender,
                location = alertLoc,
                body = "El médico ha dictaminado urgencia de ambulancia. Alerta enviada al servicio integrado de salud MSP (Ecu 911) en Quito. Unidad de terapia intensiva móvil en camino.",
                color = Color.Red,
                onDismiss = { viewModel.dismissAmbulanceAlert() }
            )
        }
    }
}

@Composable
fun RoleAccessScreen(viewModel: MediExpressViewModel) {
    var selectedRoleTab by remember { mutableStateOf("Patient") } // "Patient", "Doctor", "Driver", "Pharmacy"
    
    // Form States with realistic defaults for instant 1-click login / registration
    // Patient Form State
    var pName by remember { mutableStateOf("Carlos López") }
    var pCedula by remember { mutableStateOf("1723456789") }
    var pPhone by remember { mutableStateOf("0998765432") }
    var pEmail by remember { mutableStateOf("carlos.lopez@gmail.com") }
    var pAddress by remember { mutableStateOf("Av. Amazonas y Colón, Quito") }
    var pCard by remember { mutableStateOf("4242 1234 5678 9911") }

    // Doctor Form State
    var docName by remember { mutableStateOf("Dr. Esteban Espinoza") }
    var docSpecialty by remember { mutableStateOf("Medicina General") }
    var docFee by remember { mutableStateOf("35.0") }
    var docLicense by remember { mutableStateOf("SENESCYT-10293") }

    // Driver Form State
    var drName by remember { mutableStateOf("Ramiro Paredes") }
    var drLicense by remember { mutableStateOf("LIC-8827361") }
    var drIdCard by remember { mutableStateOf("1719283746") }
    var drVehicleType by remember { mutableStateOf("Moto") } // "Moto" or "Auto"

    // Pharmacy Form State
    var phName by remember { mutableStateOf("Farmacia Fybeca Foch") }
    var phAddress by remember { mutableStateOf("Av. Plaza y Lizardo García, Quito") }
    var phEmail by remember { mutableStateOf("foch@fybeca.com.ec") }
    var phPhone by remember { mutableStateOf("02-2556-889") }

    val scrollState = androidx.compose.foundation.rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(scrollState)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        
        // App Identity Header
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(MedicalPrimary.copy(alpha = 0.1f), RoundedCornerShape(20.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.MedicalServices,
                contentDescription = "MediExpress Logo",
                tint = MedicalPrimary,
                modifier = Modifier.size(40.dp)
            )
        }
        
        Text(
            text = "MediExpress Quito",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = MedicalTertiary,
            letterSpacing = (-1).sp
        )
        
        Text(
            text = "Selecciona tu rol para registrarte o iniciar sesión de forma rápida en la plataforma de asistencia médica integral.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp,
            modifier = Modifier.padding(horizontal = 12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Roles Selection Tabs (Visible ONLY here at startup)
        Text(
            text = "SELECCIONA TU ROL:",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MedicalPrimary,
            letterSpacing = 1.sp,
            modifier = Modifier.align(Alignment.Start)
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MedicalGrayBorder),
            color = Color(0xFFF8FAFC),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val roles = listOf(
                    "Patient" to "Paciente",
                    "Doctor" to "Médico",
                    "Driver" to "Repartidor",
                    "Pharmacy" to "Farmacia"
                )
                
                roles.forEach { (roleKey, roleLabel) ->
                    val isSelected = selectedRoleTab == roleKey
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) MedicalPrimary else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedRoleTab = roleKey }
                            .padding(vertical = 10.dp)
                            .testTag("startup_role_tab_$roleKey"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = roleLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else Color.Gray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Custom Form based on selected role
        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, MedicalGrayBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedRoleTab) {
                    "Patient" -> {
                        Text("Registro de Paciente", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MedicalTertiary)
                        
                        OutlinedTextField(
                            value = pName,
                            onValueChange = { pName = it },
                            label = { Text("Nombre Completo") },
                            modifier = Modifier.fillMaxWidth().testTag("startup_p_name"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = pCedula,
                            onValueChange = { pCedula = it },
                            label = { Text("Cédula de Identidad") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = pPhone,
                            onValueChange = { pPhone = it },
                            label = { Text("Número de Teléfono") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = pEmail,
                            onValueChange = { pEmail = it },
                            label = { Text("Correo Electrónico") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = pAddress,
                            onValueChange = { pAddress = it },
                            label = { Text("Dirección de Domicilio (Quito)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = pCard,
                            onValueChange = { pCard = it },
                            label = { Text("Tarjeta de Crédito de Pago") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                if (pName.isBlank()) {
                                    viewModel.showMessage("El nombre no puede estar vacío.")
                                    return@Button
                                }
                                viewModel.registerPatient(pName, pCedula, pPhone, pEmail, pAddress, pCard)
                                viewModel.currentRole.value = "Patient"
                                viewModel.isLoggedIn.value = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("startup_patient_submit"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("INGRESAR COMO PACIENTE", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    
                    "Doctor" -> {
                        Text("Registro de Médico Especialista", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MedicalTertiary)
                        
                        OutlinedTextField(
                            value = docName,
                            onValueChange = { docName = it },
                            label = { Text("Nombre del Profesional") },
                            modifier = Modifier.fillMaxWidth().testTag("startup_d_name"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = docSpecialty,
                            onValueChange = { docSpecialty = it },
                            label = { Text("Especialidad Médica") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = docFee,
                            onValueChange = { docFee = it },
                            label = { Text("Tarifa de Consulta ($)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = docLicense,
                            onValueChange = { docLicense = it },
                            label = { Text("Cédula/Licencia Profesional") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                if (docName.isBlank()) {
                                    viewModel.showMessage("El nombre no puede estar vacío.")
                                    return@Button
                                }
                                val fee = docFee.toDoubleOrNull() ?: 35.0
                                viewModel.registerDoctor(docName, docSpecialty, fee, docLicense)
                                viewModel.currentRole.value = "Doctor"
                                viewModel.isLoggedIn.value = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("startup_doctor_submit"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("INGRESAR COMO MÉDICO", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    "Driver" -> {
                        Text("Registro de Repartidor Motorizado", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MedicalTertiary)
                        
                        OutlinedTextField(
                            value = drName,
                            onValueChange = { drName = it },
                            label = { Text("Nombre Completo") },
                            modifier = Modifier.fillMaxWidth().testTag("startup_dr_name"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = drLicense,
                            onValueChange = { drLicense = it },
                            label = { Text("Licencia de Conducir") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = drIdCard,
                            onValueChange = { drIdCard = it },
                            label = { Text("Cédula de Identidad") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Text("Tipo de Vehículo:", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = drVehicleType == "Moto", onClick = { drVehicleType = "Moto" })
                                Text("Moto", fontSize = 13.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = drVehicleType == "Auto", onClick = { drVehicleType = "Auto" })
                                Text("Auto / Camioneta", fontSize = 13.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                if (drName.isBlank()) {
                                    viewModel.showMessage("El nombre no puede estar vacío.")
                                    return@Button
                                }
                                viewModel.registerDriver(drName, drLicense, "photo.png", drIdCard, drVehicleType)
                                viewModel.currentRole.value = "Driver"
                                viewModel.isLoggedIn.value = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("startup_driver_submit"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("INGRESAR COMO REPARTIDOR", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    "Pharmacy" -> {
                        Text("Afiliación de Establecimiento Farmacéutico", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MedicalTertiary)
                        
                        OutlinedTextField(
                            value = phName,
                            onValueChange = { phName = it },
                            label = { Text("Nombre de la Sede/Establecimiento") },
                            modifier = Modifier.fillMaxWidth().testTag("startup_ph_name"),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = phAddress,
                            onValueChange = { phAddress = it },
                            label = { Text("Dirección Física (Quito)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = phEmail,
                            onValueChange = { phEmail = it },
                            label = { Text("Email Comercial") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = phPhone,
                            onValueChange = { phPhone = it },
                            label = { Text("Teléfono de Contacto") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Button(
                            onClick = {
                                if (phName.isBlank()) {
                                    viewModel.showMessage("El nombre no puede estar vacío.")
                                    return@Button
                                }
                                viewModel.requestPharmacyAccess(phName, phEmail, phAddress, phPhone)
                                viewModel.currentRole.value = "Pharmacy"
                                viewModel.isLoggedIn.value = true
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("startup_pharmacy_submit"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("INGRESAR COMO FARMACIA", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun EmergencyOverlay(
    title: String,
    sender: String,
    location: String,
    body: String,
    color: Color,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable { /* Block touches */ }
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(3.dp, color),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Flashing beacon icon simulation
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Alert",
                    tint = color,
                    modifier = Modifier.size(64.dp)
                )
                
                Text(
                    text = title,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = color,
                    textAlign = TextAlign.Center
                )

                Divider(color = color.copy(alpha = 0.4f))

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Emisor de Alerta: Rol $sender",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ubicación Georreferenciada: $location",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = body,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = color),
                    modifier = Modifier.fillMaxWidth().testTag("dismiss_panic_button")
                ) {
                    Text("Entendido / Apagar Alerta", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
