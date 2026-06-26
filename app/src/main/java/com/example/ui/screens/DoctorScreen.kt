package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.Appointment
import com.example.ui.theme.*
import com.example.ui.viewmodel.MediExpressViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DoctorScreen(
    viewModel: MediExpressViewModel,
    modifier: Modifier = Modifier
) {
    val doctorProfile by viewModel.activeDoctorProfile.collectAsStateWithLifecycle()
    val appointments by viewModel.appointments.collectAsStateWithLifecycle()

    var showRegisterForm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
                shadowElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(ThemeIndigo100, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MedicalServices,
                                    contentDescription = "MediExpress Doctor Icon",
                                    tint = ThemeIndigo600,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "MediExpress Médico",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = MedicalTertiary,
                                    letterSpacing = (-0.5).sp
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Location",
                                        tint = ThemeIndigo600,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Ubicación: Quito Centro-Norte",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = ThemeSlate500
                                    )
                                }
                            }
                        }
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Emergency police alert button
                            IconButton(
                                onClick = { viewModel.triggerPoliceAlert("Doctor", "Av. de los Shyris y Naciones Unidas, Quito") },
                                modifier = Modifier.testTag("doctor_police_panic").size(36.dp)
                            ) {
                                Icon(Icons.Default.Emergency, contentDescription = "Pánico Policía", tint = MedicalEmergency)
                            }
                            // Hospital panic button
                            IconButton(
                                onClick = { viewModel.triggerAmbulanceAlert("Doctor", "Av. de los Shyris y Naciones Unidas, Quito") },
                                modifier = Modifier.testTag("doctor_911_panic").size(36.dp)
                            ) {
                                Icon(Icons.Default.LocalHospital, contentDescription = "Pánico Ambulancia", tint = Color.Red)
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Welcome & license/verification status badge
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ThemeIndigo100, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Especialista: ${doctorProfile?.name ?: "Especialista No Registrado"}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemeIndigo600,
                            modifier = Modifier.padding(horizontal = 4.dp).weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .background(
                                    if (doctorProfile?.isVerified == true) ThemeEmerald100 else ThemeOrange100,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (doctorProfile?.isVerified == true) "VERIFICADO" else "PENDIENTE",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (doctorProfile?.isVerified == true) ThemeEmerald600 else ThemeOrange600
                            )
                        }
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            if (doctorProfile == null) {
                // Not registered view
                DoctorRegistrationScreen(viewModel)
            } else if (doctorProfile?.isVerified == false) {
                // Pending verification view
                DoctorPendingVerificationScreen(doctorProfile?.name ?: "")
            } else {
                // Active Doctor Dashboard
                DoctorActiveDashboard(viewModel, doctorProfile!!, appointments)
            }
        }
    }
}

@Composable
fun DoctorRegistrationScreen(viewModel: MediExpressViewModel) {
    var name by remember { mutableStateOf("") }
    var specialty by remember { mutableStateOf("Medicina General / Telemedicina") }
    var price by remember { mutableStateOf("25.00") }
    var license by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.MedicalInformation,
            contentDescription = "Medical",
            tint = MedicalPrimary,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Registro de Profesional de la Salud",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MedicalTertiary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Sube tu licencia médica para visibilizarte y atender citas en Quito.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre Completo con Título") },
            placeholder = { Text("Dr. Juan Pérez") },
            modifier = Modifier.fillMaxWidth().testTag("doctor_name_register")
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = specialty,
            onValueChange = { specialty = it },
            label = { Text("Especialidad Médica") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = price,
            onValueChange = { price = it },
            label = { Text("Tarifa de Consulta ($)") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = license,
            onValueChange = { license = it },
            label = { Text("Número de Licencia Médica (SENESCYT / MSP)") },
            placeholder = { Text("LIC-MED-172945") },
            modifier = Modifier.fillMaxWidth().testTag("doctor_license_register")
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (name.isEmpty() || license.isEmpty()) {
                    viewModel.showMessage("Por favor llena todos los campos de registro.")
                    return@Button
                }
                val cost = price.toDoubleOrNull() ?: 25.0
                viewModel.registerDoctor(name, specialty, cost, license)
            },
            modifier = Modifier.fillMaxWidth().testTag("doctor_register_submit"),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
        ) {
            Icon(Icons.Default.CloudUpload, contentDescription = "Upload")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Subir Credenciales y Solicitar Aprobación")
        }
    }
}

@Composable
fun DoctorPendingVerificationScreen(doctorName: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = MedicalPrimary, strokeWidth = 4.dp)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Verificando Licencia Médica...",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MedicalPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Estimado $doctorName, estamos validando tus credenciales con el registro de salud pública de Quito para garantizar la seguridad de la plataforma.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "¡Esto tomará solo unos segundos en este simulador!",
            fontSize = 11.sp,
            color = Color.LightGray,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun DoctorActiveDashboard(
    viewModel: MediExpressViewModel,
    profile: com.example.data.entities.DoctorProfile,
    appointments: List<Appointment>
) {
    val isDoctorSimulating by viewModel.isDoctorSimulationRunning.collectAsStateWithLifecycle()
    val doctorProgress by viewModel.doctorSimulationProgress.collectAsStateWithLifecycle()
    val activeChatAppt by viewModel.activeChatAppointment.collectAsStateWithLifecycle()

    var showConfigSection by remember { mutableStateOf(false) }
    var telemedicineEnabled by remember { mutableStateOf(profile.isTelemedicineAvailable) }
    var homeEnabled by remember { mutableStateOf(profile.isHomeAvailable) }
    var feePrice by remember { mutableStateOf(profile.price.toString()) }

    val doctorAppointments = appointments.filter { it.doctorId == profile.id }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Stats and ratings
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MedicalLightBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            "Tu Reputación Médica",
                            style = MaterialTheme.typography.bodySmall,
                            color = MedicalTertiary
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Star, contentDescription = "Rating", tint = MedicalYellowRating, modifier = Modifier.size(24.dp))
                            Text(
                                text = String.format("%.1f", profile.rating),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedicalTertiary
                            )
                            Text("(${profile.ratingCount} opiniones)", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Button(
                        onClick = { showConfigSection = !showConfigSection },
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                        modifier = Modifier.testTag("doctor_config_toggle")
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Config")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showConfigSection) "Ocultar" else "Ajustes")
                    }
                }
            }
        }

        // Availability and Configuration Form
        if (showConfigSection) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Configuración de Servicios y Tarifa", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Disponible para Telemedicina", fontSize = 13.sp)
                            Switch(
                                checked = telemedicineEnabled,
                                onCheckedChange = { telemedicineEnabled = it },
                                modifier = Modifier.testTag("telemedicine_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Disponible para Consulta a Domicilio", fontSize = 13.sp)
                            Switch(
                                checked = homeEnabled,
                                onCheckedChange = { homeEnabled = it },
                                modifier = Modifier.testTag("home_switch")
                            )
                        }

                        OutlinedTextField(
                            value = feePrice,
                            onValueChange = { feePrice = it },
                            label = { Text("Mi Tarifa de Consulta ($)") },
                            modifier = Modifier.fillMaxWidth().testTag("doctor_fee_input")
                        )

                        Button(
                            onClick = {
                                val parsedPrice = feePrice.toDoubleOrNull() ?: profile.price
                                viewModel.updateDoctorAvailability(telemedicineEnabled, homeEnabled, parsedPrice)
                                showConfigSection = false
                            },
                            modifier = Modifier.fillMaxWidth().testTag("doctor_save_config"),
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
                        ) {
                            Text("Guardar Configuración")
                        }

                        Button(
                            onClick = {
                                showConfigSection = false
                                viewModel.logout()
                            },
                            modifier = Modifier.fillMaxWidth().testTag("doctor_logout_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Salir", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cerrar Sesión")
                        }
                    }
                }
            }
        }

        // Alerts / Requests Section
        item {
            Text(
                text = "Alertas de Citas Médicas (Quito)",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MedicalTertiary
            )
        }

        val pendingAppointments = doctorAppointments.filter { it.status == "Pendiente" }
        if (pendingAppointments.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.NotificationsNone, contentDescription = "No alerts", tint = Color.LightGray, modifier = Modifier.size(40.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No tienes alertas de citas pendientes en este momento.", fontSize = 13.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    }
                }
            }
        } else {
            items(pendingAppointments) { appt ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MedicalPrimary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Box(
                                modifier = Modifier
                                    .background(MedicalLightBlue, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(appt.type, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MedicalPrimary)
                            }
                            Text(
                                text = "Valor: $${appt.price}",
                                fontWeight = FontWeight.Bold,
                                color = MedicalTertiary
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Solicitante: Carlos Andrade (Paciente)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        if (appt.familyMemberId != null) {
                            Text(
                                text = "Paciente Final: Familiar Registrado",
                                fontSize = 12.sp,
                                color = MedicalSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Text("Fecha propuesta: ${appt.date} a las ${appt.time}", fontSize = 12.sp)
                        Text("Ubicación: Quito (Centro/Norte)", fontSize = 12.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.respondToAppointment(appt.id, false) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                                modifier = Modifier.weight(1f).testTag("reject_appt_${appt.id}")
                            ) {
                                Text("Rechazar", color = Color.DarkGray)
                            }
                            Button(
                                onClick = { viewModel.respondToAppointment(appt.id, true) },
                                colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                                modifier = Modifier.weight(1f).testTag("accept_appt_${appt.id}")
                            ) {
                                Text("Aceptar")
                            }
                        }
                    }
                }
            }
        }

        // Active Appointments Consultation console
        val activeAppointments = doctorAppointments.filter { it.status == "Aceptada" }
        if (activeAppointments.isNotEmpty()) {
            item {
                Text(
                    text = "Consultas Activas por Atender",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MedicalSecondary
                )
            }

            items(activeAppointments) { appt ->
                var diagnosis by remember { mutableStateOf("") }
                var symptoms by remember { mutableStateOf("") }
                var recipeNotes by remember { mutableStateOf("") }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(2.dp, MedicalSecondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Cita en Curso #${appt.id}", fontWeight = FontWeight.Bold, color = MedicalSecondary)
                            Text("Paciente ID: ${appt.patientId}", fontSize = 11.sp, color = Color.Gray)
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Tipo de Consulta: ${appt.type}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Text("Paciente: Carlos Andrade", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text("Ubicación: Quito (Sector Amazonas)", fontSize = 12.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.activeChatAppointment.value = appt },
                                colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("doctor_chat_patient_button_${appt.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Chat,
                                    contentDescription = "Chat",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Chat Paciente", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            if (appt.type == "Domicilio") {
                                if (viewModel.trackingAppointmentId.value == appt.id && isDoctorSimulating) {
                                    Button(
                                        onClick = {},
                                        enabled = false,
                                        colors = ButtonDefaults.buttonColors(containerColor = ThemeOrange600),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1.3f)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("En Camino... (${(doctorProgress * 100).toInt()}%)", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else if (appt.isEnCamino) {
                                    Button(
                                        onClick = {},
                                        enabled = false,
                                        colors = ButtonDefaults.buttonColors(containerColor = ThemeEmerald600),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1.3f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "Llegó",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Llegaste", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Button(
                                        onClick = { viewModel.startDoctorDeliverySimulation(appt.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ThemeOrange600),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .testTag("doctor_start_gps_button_${appt.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DirectionsCar,
                                            contentDescription = "GPS",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Iniciar Viaje", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Registrar Consulta & Ficha Clínica:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        
                        OutlinedTextField(
                            value = symptoms,
                            onValueChange = { symptoms = it },
                            label = { Text("Síntomas reportados") },
                            placeholder = { Text("Dolor de cabeza, fiebre alta") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = diagnosis,
                            onValueChange = { diagnosis = it },
                            label = { Text("Diagnóstico Clínico") },
                            placeholder = { Text("Infección de garganta leve") },
                            modifier = Modifier.fillMaxWidth().testTag("doctor_diagnosis_input")
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = recipeNotes,
                            onValueChange = { recipeNotes = it },
                            label = { Text("Receta Médica Digital (Fórmula)") },
                            placeholder = { Text("Amoxicilina 500mg cada 8 horas por 7 días") },
                            modifier = Modifier.fillMaxWidth().testTag("doctor_prescription_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (diagnosis.isEmpty() || symptoms.isEmpty()) {
                                    viewModel.showMessage("Ingresa síntomas y diagnóstico para poder completar la consulta.")
                                    return@Button
                                }
                                viewModel.completeAppointment(appt.id, diagnosis, symptoms, recipeNotes)
                            },
                            modifier = Modifier.fillMaxWidth().testTag("doctor_complete_appt_${appt.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalSecondary)
                        ) {
                            Icon(Icons.Default.AssignmentTurnedIn, contentDescription = "Done")
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Finalizar Cita y Enviar Receta")
                        }
                    }
                }
            }
        }

        // Past appointments rating
        val ratedAppointments = doctorAppointments.filter { it.status == "Pagada" && it.patientRating == 0f }
        if (ratedAppointments.isNotEmpty()) {
            item {
                Text(
                    text = "Calificar a tus Pacientes Atendidos",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MedicalTertiary
                )
            }

            items(ratedAppointments) { appt ->
                var rateStars by remember { mutableStateOf(5f) }
                var comment by remember { mutableStateOf("") }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Consulta #${appt.id} Finalizada y Pagada", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("Paciente: Carlos Andrade", fontSize = 12.sp, color = Color.Gray)
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Calificación del Paciente (Histórico Público):", fontSize = 11.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (1..5).forEach { star ->
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "*",
                                    tint = if (rateStars >= star) MedicalYellowRating else Color.LightGray,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clickable { rateStars = star.toFloat() }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = comment,
                            onValueChange = { comment = it },
                            label = { Text("Comentario de conducta del paciente") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.ratePatient(appt.id, rateStars, comment) },
                            modifier = Modifier.fillMaxWidth().testTag("doctor_rate_patient_${appt.id}")
                        ) {
                            Text("Enviar Calificación del Paciente")
                        }
                    }
                }
            }
        }
    }

    if (activeChatAppt != null) {
        AppointmentChatDialog(
            viewModel = viewModel,
            onDismiss = { viewModel.activeChatAppointment.value = null }
        )
    }
}
