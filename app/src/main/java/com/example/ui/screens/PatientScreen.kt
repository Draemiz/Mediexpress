package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.MediExpressViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientScreen(
    viewModel: MediExpressViewModel,
    modifier: Modifier = Modifier
) {
    val patient by viewModel.patientProfile.collectAsStateWithLifecycle()
    val familyList by viewModel.familyMembers.collectAsStateWithLifecycle()
    val doctorList by viewModel.doctors.collectAsStateWithLifecycle()
    val pharmaciesList by viewModel.pharmacies.collectAsStateWithLifecycle()
    val productsList by viewModel.allProducts.collectAsStateWithLifecycle()
    val appointmentsList by viewModel.appointments.collectAsStateWithLifecycle()
    val ordersList by viewModel.deliveryOrders.collectAsStateWithLifecycle()
    val recordsList by viewModel.patientMedicalRecords.collectAsStateWithLifecycle()
    val activeChatAppt by viewModel.activeChatAppointment.collectAsStateWithLifecycle()

    val activeTab by viewModel.patientActiveTab.collectAsStateWithLifecycle()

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
                                    .background(MedicalPrimary, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MedicalServices,
                                    contentDescription = "MediExpress Icon",
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "MediExpress",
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
                                        tint = MedicalPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Quito, Amazonas",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = ThemeSlate500
                                    )
                                }
                            }
                        }
                        
                        // Profile avatar with dynamic touch scale feedback
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .border(2.dp, MedicalLightBlue, CircleShape)
                                .background(ThemeSky50, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Profile",
                                tint = MedicalPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Welcome banner asking "How are you feeling today?" with Emergency 911 button
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ThemeSky50, RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "¿Cómo te sientes hoy, ${patient?.name?.split(" ")?.firstOrNull() ?: "Paciente"}?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = ThemeSky800,
                            modifier = Modifier.padding(horizontal = 4.dp).weight(1f)
                        )
                        Button(
                            onClick = { viewModel.triggerPoliceAlert("Paciente", "Quito, Av. Amazonas") },
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("panic_button")
                        ) {
                            Text(
                                text = "URGENCIAS 911",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                shadowElevation = 8.dp,
                border = BorderStroke(1.dp, MedicalGrayBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                NavigationBar(
                    containerColor = Color.Transparent,
                    tonalElevation = 0.dp,
                    modifier = Modifier.navigationBarsPadding()
                ) {
                    NavigationBarItem(
                        selected = activeTab == "inicio",
                        onClick = { viewModel.patientActiveTab.value = "inicio" },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                        label = { Text("Inicio", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = activeTab == "citas",
                        onClick = { viewModel.patientActiveTab.value = "citas" },
                        icon = { Icon(Icons.Default.MedicalServices, contentDescription = "Citas") },
                        label = { Text("Citas", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = activeTab == "medicinas",
                        onClick = { viewModel.patientActiveTab.value = "medicinas" },
                        icon = { Icon(Icons.Default.LocalPharmacy, contentDescription = "Medicinas") },
                        label = { Text("Medicinas", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                    )
                    NavigationBarItem(
                        selected = activeTab == "historial",
                        onClick = { viewModel.patientActiveTab.value = "historial" },
                        icon = { Icon(Icons.Default.History, contentDescription = "Historial") },
                        label = { Text("Historial", fontWeight = FontWeight.Bold, fontSize = 11.sp) }
                    )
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
            when (activeTab) {
                "inicio" -> PatientHomeTab(viewModel, patient, familyList, recordsList)
                "citas" -> PatientCitasTab(viewModel, doctorList, familyList, appointmentsList)
                "medicinas" -> PatientMedicinasTab(viewModel, pharmaciesList, productsList, ordersList)
                "historial" -> PatientHistorialTab(viewModel, appointmentsList, ordersList)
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

@Composable
fun PatientHomeTab(
    viewModel: MediExpressViewModel,
    patient: PatientProfile?,
    familyList: List<FamilyMember>,
    recordsList: List<MedicalRecord>
) {
    var showProfileDialog by remember { mutableStateOf(false) }
    var showFamilyDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Banner Promo
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bienvenido a MediExpress",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Atención médica integral y medicamentos a domicilio en la ciudad de Quito.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.HealthAndSafety,
                        contentDescription = "Health",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(56.dp)
                    )
                }
            }
        }

        // Quick Stats / Info Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showProfileDialog = true },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Profile", tint = MedicalPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Mi Perfil", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(patient?.cedula?.let { "C.I. $it" } ?: "Configurar", fontSize = 11.sp, color = Color.Gray)
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { showFamilyDialog = true },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.People, contentDescription = "Family", tint = MedicalSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Mi Familia", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("${familyList.size} registrados", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }

        // Family Members List Quick view
        if (familyList.isNotEmpty()) {
            item {
                Text("Cargas Familiares y Mascotas", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MedicalTertiary)
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    familyList.forEach { member ->
                        val icon = when (member.category) {
                            "Hijo" -> Icons.Default.ChildCare
                            "Mascota" -> Icons.Default.Pets
                            "Adulto Mayor" -> Icons.Default.Elderly
                            else -> Icons.Default.Accessible
                        }
                        Box(
                            modifier = Modifier
                                .background(MedicalLightBlue, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(icon, contentDescription = member.category, tint = MedicalPrimary, modifier = Modifier.size(18.dp))
                                Column {
                                    Text(member.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${member.age} años", fontSize = 10.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Historial Clínico Digital
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Historial Clínico Digital",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MedicalTertiary
                )
                Icon(Icons.Default.Lock, contentDescription = "Secure", tint = Color.Gray, modifier = Modifier.size(16.dp))
            }
        }

        if (recordsList.isEmpty()) {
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
                        Icon(Icons.Default.MedicalInformation, contentDescription = "No records", tint = Color.LightGray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "No tienes expedientes clínicos registrados.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Tus recetas y diagnósticos aparecerán aquí tras finalizar una cita médica.",
                            fontSize = 11.sp,
                            color = Color.LightGray,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(recordsList) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Consulta Digital - ${record.date}",
                                fontWeight = FontWeight.Bold,
                                color = MedicalPrimary,
                                fontSize = 14.sp
                            )
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (record.isPrescriptionVerified) Color(0xFFE8F5E9) else Color(0xFFECEFF1),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = if (record.isPrescriptionVerified) "Receta Verificada" else "Sin Receta",
                                    fontSize = 10.sp,
                                    color = if (record.isPrescriptionVerified) Color(0xFF2E7D32) else Color.Gray,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Médico: ${record.doctorName}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Síntomas: ${record.symptoms}", fontSize = 12.sp)
                        Text(text = "Diagnóstico: ${record.diagnosis}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        
                        if (record.prescriptionNotes.isNotEmpty()) {
                            Divider(modifier = Modifier.padding(vertical = 8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Default.ReceiptLong, contentDescription = "Rx", tint = MedicalSecondary, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "Receta: ${record.prescriptionNotes}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Patient Profile Dialog
    if (showProfileDialog) {
        var name by remember { mutableStateOf(patient?.name ?: "") }
        var cedula by remember { mutableStateOf(patient?.cedula ?: "") }
        var phone by remember { mutableStateOf(patient?.phone ?: "") }
        var email by remember { mutableStateOf(patient?.email ?: "") }
        var address by remember { mutableStateOf(patient?.address ?: "") }
        var creditCard by remember { mutableStateOf(patient?.creditCardNum ?: "") }

        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            title = { Text("Mi Perfil de Paciente", fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    item {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Nombre Completo") },
                            modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = cedula,
                            onValueChange = { cedula = it },
                            label = { Text("Cédula de Identidad") },
                            modifier = Modifier.fillMaxWidth().testTag("profile_cedula_input")
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Teléfono de Contacto") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = address,
                            onValueChange = { address = it },
                            label = { Text("Ubicación de Domicilio (Quito)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = creditCard,
                            onValueChange = { creditCard = it },
                            label = { Text("Tarjeta de Crédito (Registro Pago)") },
                            placeholder = { Text("4242 •••• •••• 1234") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                showProfileDialog = false
                                viewModel.logout()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                            modifier = Modifier.fillMaxWidth().testTag("patient_logout_button")
                        ) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Salir", tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Cerrar Sesión", color = Color.White)
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.registerPatient(name, cedula, phone, email, address, creditCard)
                        showProfileDialog = false
                    },
                    modifier = Modifier.testTag("save_profile_button")
                ) {
                    Text("Guardar Cambios")
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    // Family Dialog
    if (showFamilyDialog) {
        var showAddForm by remember { mutableStateOf(false) }
        var famName by remember { mutableStateOf("") }
        var famCategory by remember { mutableStateOf("Hijo") }
        var famAge by remember { mutableStateOf("") }
        var famDetails by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showFamilyDialog = false },
            title = { Text("Cargas Familiares y Mascotas", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (showAddForm) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MedicalLightBlue),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Registrar Familiar / Mascota", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                OutlinedTextField(
                                    value = famName,
                                    onValueChange = { famName = it },
                                    label = { Text("Nombre") },
                                    modifier = Modifier.fillMaxWidth().testTag("family_name_input")
                                )
                                // Category Selection
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    val cats = listOf("Hijo", "Adulto Mayor", "Discapacidad", "Mascota")
                                    cats.forEach { cat ->
                                        Box(
                                            modifier = Modifier
                                                .background(
                                                    if (famCategory == cat) MedicalPrimary else Color.White,
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .border(1.dp, MedicalPrimary, RoundedCornerShape(8.dp))
                                                .clickable { famCategory = cat }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        ) {
                                            Text(
                                                cat,
                                                fontSize = 9.sp,
                                                color = if (famCategory == cat) Color.White else MedicalPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                                OutlinedTextField(
                                    value = famAge,
                                    onValueChange = { famAge = it },
                                    label = { Text("Edad") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = famDetails,
                                    onValueChange = { famDetails = it },
                                    label = { Text("Detalles médicos (Alergias, etc.)") },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = { showAddForm = false }) {
                                        Text("Cancelar")
                                    }
                                    Button(
                                        onClick = {
                                            val ageInt = famAge.toIntOrNull() ?: 0
                                            viewModel.addFamilyMember(famName, famCategory, ageInt, famDetails)
                                            famName = ""
                                            famAge = ""
                                            famDetails = ""
                                            showAddForm = false
                                        },
                                        modifier = Modifier.testTag("submit_family_button")
                                    ) {
                                        Text("Añadir")
                                    }
                                }
                            }
                        }
                    } else {
                        Button(
                            onClick = { showAddForm = true },
                            modifier = Modifier.fillMaxWidth().testTag("add_family_button")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Registrar Nuevo Miembro")
                        }
                    }

                    Divider()

                    LazyColumn(modifier = Modifier.heightIn(max = 200.dp)) {
                        items(familyList) { member ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(member.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("${member.category} • ${member.age} años", fontSize = 11.sp, color = Color.Gray)
                                    if (member.details.isNotEmpty()) {
                                        Text(member.details, fontSize = 11.sp, color = MedicalEmergency)
                                    }
                                }
                                IconButton(onClick = { viewModel.deleteFamilyMember(member.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                                }
                            }
                            Divider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showFamilyDialog = false }) {
                    Text("Cerrar")
                }
            }
        )
    }
}

@Composable
fun PatientCitasTab(
    viewModel: MediExpressViewModel,
    doctors: List<DoctorProfile>,
    familyList: List<FamilyMember>,
    appointments: List<Appointment>
) {
    var showBookingDialog by remember { mutableStateOf(false) }
    var selectedDoc by remember { mutableStateOf<DoctorProfile?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredDoctors = remember(doctors, searchQuery) {
        doctors.filter { doc ->
            doc.name.contains(searchQuery, ignoreCase = true) ||
            doc.specialty.contains(searchQuery, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Médicos Disponibles en Quito",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MedicalTertiary
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Buscar por médico o especialidad...", fontSize = 14.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Buscar",
                            tint = MedicalPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("doctor_search_clear").size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Limpiar",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MedicalPrimary,
                        unfocusedBorderColor = MedicalGrayBorder,
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_search_input")
                )
            }
        }

        if (filteredDoctors.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Sin resultados",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No se encontraron resultados",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MedicalTertiary
                        )
                        Text(
                            text = "No hallamos médicos ni especialidades que coincidan con \"$searchQuery\". Intenta con otra búsqueda.",
                            fontSize = 13.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = { searchQuery = "" },
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
                        ) {
                            Text("Limpiar Búsqueda")
                        }
                    }
                }
            }
        }

        items(filteredDoctors) { doctor ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doctor.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text(doctor.specialty, color = MedicalPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                        // Rating Badge
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Default.Star, contentDescription = "Rating", tint = MedicalYellowRating, modifier = Modifier.size(16.dp))
                            Text("${doctor.rating}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text("(${doctor.ratingCount})", color = Color.Gray, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (doctor.isTelemedicineAvailable) {
                            Box(
                                modifier = Modifier
                                    .background(MedicalLightBlue, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Videocam, contentDescription = "Tele", tint = MedicalPrimary, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Telemedicina", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MedicalPrimary)
                                }
                            }
                        }
                        if (doctor.isHomeAvailable) {
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFFE0F2F1), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.HomeWork, contentDescription = "Home", tint = Color(0xFF00796B), modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Domicilio", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF00796B))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Costo: $${doctor.price}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MedicalOnSurface
                        )
                        Button(
                            onClick = {
                                selectedDoc = doctor
                                viewModel.selectedDoctorForBooking.value = doctor
                                showBookingDialog = true
                            },
                            modifier = Modifier.testTag("book_appointment_${doctor.id}")
                        ) {
                            Text("Reservar Cita")
                        }
                    }
                }
            }
        }
    }

    // Booking Dialog
    if (showBookingDialog && selectedDoc != null) {
        val doctor = selectedDoc!!
        var selectForSelf by remember { mutableStateOf(true) }
        var selectedFamilyMember by remember { mutableStateOf<FamilyMember?>(null) }
        var appointmentType by remember { mutableStateOf(if (doctor.isTelemedicineAvailable) "Telemedicina" else "Domicilio") }
        var bookingDate by remember { mutableStateOf("2026-06-25") }
        var bookingTime by remember { mutableStateOf("10:00 AM") }

        AlertDialog(
            onDismissRequest = { showBookingDialog = false },
            title = { Text("Agendar Cita Médica", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Especialista: ${doctor.name}", fontWeight = FontWeight.Medium)
                    
                    // Patient Selection (For self or member)
                    Text("¿Para quién es la cita?", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { selectForSelf = true; selectedFamilyMember = null },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectForSelf) MedicalPrimary else Color.LightGray
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Para Mí")
                        }
                        Button(
                            onClick = { selectForSelf = false },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!selectForSelf) MedicalPrimary else Color.LightGray
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Mi Familia")
                        }
                    }

                    if (!selectForSelf) {
                        if (familyList.isEmpty()) {
                            Text("No tienes familiares registrados. Ve a Inicio -> Mi Familia.", color = Color.Red, fontSize = 11.sp)
                        } else {
                            Text("Selecciona un miembro familiar:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                familyList.forEach { member ->
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                if (selectedFamilyMember?.id == member.id) MedicalSecondary else Color.White,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .border(1.dp, MedicalSecondary, RoundedCornerShape(8.dp))
                                            .clickable { selectedFamilyMember = member }
                                            .padding(horizontal = 8.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            member.name,
                                            fontSize = 11.sp,
                                            color = if (selectedFamilyMember?.id == member.id) Color.White else MedicalSecondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Appointment Type Selection
                    Text("Tipo de Consulta:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (doctor.isTelemedicineAvailable) {
                            Button(
                                onClick = { appointmentType = "Telemedicina" },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (appointmentType == "Telemedicina") MedicalPrimary else Color.LightGray
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Videocam, contentDescription = "Tele")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Telemedicina")
                            }
                        }
                        if (doctor.isHomeAvailable) {
                            Button(
                                onClick = { appointmentType = "Domicilio" },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (appointmentType == "Domicilio") MedicalPrimary else Color.LightGray
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.HomeWork, contentDescription = "Home")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Domicilio")
                            }
                        }
                    }

                    // Date & Time Selectors
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = bookingDate,
                            onValueChange = { bookingDate = it },
                            label = { Text("Fecha") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = bookingTime,
                            onValueChange = { bookingTime = it },
                            label = { Text("Hora") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!selectForSelf && selectedFamilyMember == null) {
                            viewModel.showMessage("Por favor selecciona un familiar")
                            return@Button
                        }
                        viewModel.bookAppointment(
                            familyMemberId = selectedFamilyMember?.id,
                            type = appointmentType,
                            date = bookingDate,
                            time = bookingTime
                        )
                        showBookingDialog = false
                    },
                    modifier = Modifier.testTag("confirm_booking_button")
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showBookingDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun PatientMedicinasTab(
    viewModel: MediExpressViewModel,
    pharmacies: List<PharmacyProfile>,
    products: List<ProductEntity>,
    orders: List<DeliveryOrder>
) {
    val selectedPharmacy by viewModel.selectedPharmacyForMedication.collectAsStateWithLifecycle()
    val cartItems by viewModel.cart.collectAsStateWithLifecycle()
    var prescriptionMockUri by remember { mutableStateOf<String?>(null) }
    var cardNumber by remember { mutableStateOf("4242 1234 5678 9911") }
    var isNewCardSelected by remember { mutableStateOf(false) }
    var cardHolderName by remember { mutableStateOf("Carlos Andrade") }
    var cardExpiry by remember { mutableStateOf("12/28") }
    var cardCvv by remember { mutableStateOf("123") }

    var productToConfigure by remember { mutableStateOf<ProductEntity?>(null) }
    var showQuantityDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (selectedPharmacy == null) {
            Text(
                "Selecciona una Farmacia en Quito",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MedicalTertiary,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(pharmacies) { ph ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.selectedPharmacyForMedication.value = ph },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalPharmacy, contentDescription = "Ph", tint = MedicalSecondary, modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ph.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text(ph.address, fontSize = 12.sp, color = Color.Gray)
                                Text("Teléfono: ${ph.phone}", fontSize = 11.sp, color = Color.LightGray)
                            }
                            Icon(Icons.Default.ArrowForwardIos, contentDescription = "Go", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        } else {
            val ph = selectedPharmacy!!
            val pharmacyProducts = products.filter { it.pharmacyId == ph.id }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.selectedPharmacyForMedication.value = null }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                }
                Text(ph.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MedicalPrimary)
                Box(modifier = Modifier.size(48.dp)) {
                    if (cartItems.isNotEmpty()) {
                        Badge(modifier = Modifier.align(Alignment.TopEnd)) {
                            Text("${cartItems.values.sum()}")
                        }
                    }
                    Icon(Icons.Default.ShoppingCart, contentDescription = "Cart", modifier = Modifier.align(Alignment.Center))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Cart details & Checkout Panel
            if (cartItems.isNotEmpty()) {
                val totalCost = cartItems.map { (id, qty) ->
                    val prod = products.find { it.id == id }
                    (prod?.price ?: 0.0) * qty
                }.sum()

                val rxRequired = cartItems.keys.any { id ->
                    products.find { id == id }?.isRxRequired == true
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MedicalLightBlue),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Resumen del Pedido:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        cartItems.forEach { (id, qty) ->
                            val prod = products.find { it.id == id }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (prod != null) {
                                            productToConfigure = prod
                                            showQuantityDialog = true
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Editar",
                                        tint = MedicalPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("${prod?.name} x$qty", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                }
                                Text(String.format("$%.2f", (prod?.price ?: 0.0) * qty), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total:", fontWeight = FontWeight.Bold)
                            Text(String.format("$%.2f", totalCost), fontWeight = FontWeight.Bold, color = MedicalTertiary)
                        }

                        if (rxRequired) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.Warning, contentDescription = "Rx", tint = MedicalEmergency, modifier = Modifier.size(16.dp))
                                Text("REQUIERE RECETA MÉDICA VERIFICADA", fontWeight = FontWeight.Bold, fontSize = 10.sp, color = MedicalEmergency)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            if (prescriptionMockUri == null) {
                                Button(
                                    onClick = { prescriptionMockUri = "FOTO_RECETA_MEDICA_QUITO_VALID_09.png" },
                                    colors = ButtonDefaults.buttonColors(containerColor = MedicalEmergency),
                                    modifier = Modifier.fillMaxWidth().testTag("upload_prescription_button")
                                ) {
                                    Icon(Icons.Default.PhotoCamera, contentDescription = "Upload")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Subir Foto de Receta")
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text("Receta: $prescriptionMockUri", fontSize = 11.sp, color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                                    TextButton(onClick = { prescriptionMockUri = null }) {
                                        Text("Remover", color = Color.Red, fontSize = 11.sp)
                                    }
                                }
                            }
                        }

                        // Physical Credit Card Widget Representation
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF0F2027),
                                            Color(0xFF203A43),
                                            Color(0xFF2C5364)
                                        )
                                    )
                                )
                                .padding(16.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.CreditCard, contentDescription = "Card Chip", tint = Color(0xFFFFD700), modifier = Modifier.size(32.dp))
                                    Text("VISA", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp, fontStyle = FontStyle.Italic)
                                }
                                Text(
                                    if (isNewCardSelected) {
                                        if (cardNumber.isEmpty()) "**** **** **** ****" else cardNumber
                                    } else {
                                        "4242 1234 5678 9911"
                                    },
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 2.sp
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("TITULAR", fontSize = 8.sp, color = Color.LightGray)
                                        Text(
                                            (if (isNewCardSelected) cardHolderName.uppercase() else "CARLOS ANDRADE").takeIf { it.isNotEmpty() } ?: "NOMBRE COMPLETO",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("VENCE", fontSize = 8.sp, color = Color.LightGray)
                                        Text(
                                            (if (isNewCardSelected) cardExpiry else "12/28").takeIf { it.isNotEmpty() } ?: "MM/YY",
                                            color = Color.White,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        
                        // Selector: Guardada vs Nueva
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { isNewCardSelected = false },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!isNewCardSelected) MedicalPrimary else Color.LightGray
                                )
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = "Guardada", modifier = Modifier.size(16.dp).takeIf { !isNewCardSelected } ?: Modifier.size(0.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Tarjeta Guardada", fontSize = 11.sp)
                            }
                            Button(
                                onClick = { 
                                    isNewCardSelected = true
                                    if (cardNumber == "4242 1234 5678 9911") {
                                        cardNumber = ""
                                        cardHolderName = ""
                                        cardExpiry = ""
                                        cardCvv = ""
                                    }
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isNewCardSelected) MedicalPrimary else Color.LightGray
                                )
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Nueva", modifier = Modifier.size(16.dp).takeIf { isNewCardSelected } ?: Modifier.size(0.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Nueva Tarjeta", fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        if (isNewCardSelected) {
                            // Fields to introduce new card
                            OutlinedTextField(
                                value = cardNumber,
                                onValueChange = { cardNumber = it },
                                label = { Text("Número de Tarjeta") },
                                modifier = Modifier.fillMaxWidth().testTag("input_new_card_number"),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = cardExpiry,
                                    onValueChange = { cardExpiry = it },
                                    label = { Text("Expiración (MM/YY)") },
                                    modifier = Modifier.weight(1f).testTag("input_new_card_expiry"),
                                    singleLine = true
                                )
                                OutlinedTextField(
                                    value = cardCvv,
                                    onValueChange = { cardCvv = it },
                                    label = { Text("CVV") },
                                    modifier = Modifier.weight(1f).testTag("input_new_card_cvv"),
                                    singleLine = true
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = cardHolderName,
                                onValueChange = { cardHolderName = it },
                                label = { Text("Titular de la Tarjeta") },
                                modifier = Modifier.fillMaxWidth().testTag("input_new_card_holder"),
                                singleLine = true
                            )
                        } else {
                            // Pre-selected Card Info
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F8E9)),
                                border = BorderStroke(1.dp, Color(0xFF81C784)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Default.CreditCard, contentDescription = "Visa", tint = Color(0xFF2E7D32))
                                    Column {
                                        Text("Visa terminada en •••• 9911", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                        Text("Titular: Carlos Andrade • Exp: 12/28", fontSize = 10.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (rxRequired && prescriptionMockUri == null) {
                                    viewModel.showMessage("Sube una foto de tu receta médica para proceder.")
                                    return@Button
                                }
                                if (isNewCardSelected) {
                                    if (cardNumber.isEmpty() || cardExpiry.isEmpty() || cardCvv.isEmpty() || cardHolderName.isEmpty()) {
                                        viewModel.showMessage("Por favor, completa todos los campos de la tarjeta.")
                                        return@Button
                                    }
                                }
                                viewModel.checkoutDelivery(
                                    pharmacyId = ph.id,
                                    total = totalCost,
                                    hasRxRequired = rxRequired,
                                    prescriptionPhoto = prescriptionMockUri
                                )
                                prescriptionMockUri = null
                            },
                            modifier = Modifier.fillMaxWidth().testTag("checkout_medicines_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
                        ) {
                            Text("Confirmar Pago y Pedir Delivery")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Products list
            Text("Medicamentos & Promociones:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(pharmacyProducts) { p ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(p.name, fontWeight = FontWeight.Bold)
                                if (p.promotion != null) {
                                    Box(
                                        modifier = Modifier
                                            .background(Color(0xFFFFE082), RoundedCornerShape(6.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(p.promotion, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE65100))
                                    }
                                }
                            }
                            Text(p.description, fontSize = 11.sp, color = Color.Gray)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("$${p.price}", fontWeight = FontWeight.Bold, color = MedicalPrimary, fontSize = 15.sp)
                                    if (p.isRxRequired) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFFFEBEE), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text("Receta", fontSize = 8.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                                Button(
                                    onClick = {
                                        productToConfigure = p
                                        showQuantityDialog = true
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("add_to_cart_${p.id}")
                                ) {
                                    Text("Añadir", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQuantityDialog && productToConfigure != null) {
        val prod = productToConfigure!!
        var doseIsOnceADay by remember { mutableStateOf(false) }
        val maxLimit = if (doseIsOnceADay) 31 else 60
        var selectedQuantity by remember { mutableStateOf(cartItems[prod.id] ?: 10) }

        LaunchedEffect(doseIsOnceADay) {
            if (selectedQuantity > maxLimit) {
                selectedQuantity = maxLimit
            }
        }

        AlertDialog(
            onDismissRequest = {
                showQuantityDialog = false
                productToConfigure = null
            },
            title = {
                Text(
                    text = "Configurar Cantidad",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MedicalTertiary
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = prod.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MedicalPrimary
                    )
                    Text(
                        text = prod.description,
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Divider()

                    Text(
                        text = "Frecuencia de Suministro:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MedicalTertiary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Option A: 1 al día
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = 1.5.dp,
                                    color = if (doseIsOnceADay) MedicalPrimary else Color.LightGray,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .background(
                                    if (doseIsOnceADay) MedicalPrimary.copy(alpha = 0.05f) else Color.White,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { doseIsOnceADay = true }
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("1 al Día", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (doseIsOnceADay) MedicalPrimary else Color.DarkGray)
                                Text("Tope: 31 pastillas", fontSize = 10.sp, color = Color.Gray)
                            }
                        }

                        // Option B: Más de 1 al día
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .border(
                                    width = 1.5.dp,
                                    color = if (!doseIsOnceADay) MedicalPrimary else Color.LightGray,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .background(
                                    if (!doseIsOnceADay) MedicalPrimary.copy(alpha = 0.05f) else Color.White,
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { doseIsOnceADay = false }
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Varios / Día", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (!doseIsOnceADay) MedicalPrimary else Color.DarkGray)
                                Text("Tope: 60 pastillas", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }

                    Divider()

                    Text(
                        text = "¿Cuántas pastillas necesitas?",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MedicalTertiary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { if (selectedQuantity > 1) selectedQuantity-- },
                            modifier = Modifier
                                .border(1.dp, MedicalPrimary, RoundedCornerShape(8.dp))
                                .size(36.dp)
                        ) {
                            Icon(Icons.Default.Remove, contentDescription = "Menos", tint = MedicalPrimary)
                        }

                        Text(
                            text = "$selectedQuantity",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = MedicalPrimary,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )

                        IconButton(
                            onClick = { if (selectedQuantity < maxLimit) selectedQuantity++ },
                            modifier = Modifier
                                .border(1.dp, MedicalPrimary, RoundedCornerShape(8.dp))
                                .size(36.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Más", tint = MedicalPrimary)
                        }
                    }

                    Text(
                        text = if (doseIsOnceADay) "Tope máximo de 31 pastillas (1 al día)." else "Tope máximo de 60 pastillas para el mes.",
                        fontSize = 11.sp,
                        color = Color.Gray,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addToCartWithQuantity(prod, selectedQuantity)
                        showQuantityDialog = false
                        productToConfigure = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
                ) {
                    Text("Confirmar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showQuantityDialog = false
                        productToConfigure = null
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun PatientHistorialTab(
    viewModel: MediExpressViewModel,
    appointments: List<Appointment>,
    orders: List<DeliveryOrder>
) {
    val viewSelection by viewModel.patientHistorialSubTab.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = { viewModel.patientHistorialSubTab.value = "citas" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewSelection == "citas") MedicalPrimary else Color.LightGray
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Mis Consultas")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { viewModel.patientHistorialSubTab.value = "pedidos" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (viewSelection == "pedidos") MedicalPrimary else Color.LightGray
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Mis Delivery")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (viewSelection == "citas") {
            if (appointments.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No registras consultas aún", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(appointments) { appt ->
                        var showRatingSection by remember { mutableStateOf(false) }
                        var rateStars by remember { mutableStateOf(5f) }
                        var rateComment by remember { mutableStateOf("") }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Cita Médica #${appt.id}", fontWeight = FontWeight.Bold)
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                when (appt.status) {
                                                    "Completada" -> Color(0xFFE8F5E9)
                                                    "Pagada" -> Color(0xFFE3F2FD)
                                                    "Aceptada" -> Color(0xFFFFF3E0)
                                                    "Rechazada" -> Color(0xFFFFEBEE)
                                                    else -> Color(0xFFECEFF1)
                                                },
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            appt.status,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (appt.status) {
                                                "Completada" -> Color(0xFF2E7D32)
                                                "Pagada" -> MedicalPrimary
                                                "Aceptada" -> Color(0xFFE65100)
                                                "Rechazada" -> Color(0xFFC62828)
                                                else -> Color.DarkGray
                                            }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Fecha: ${appt.date} • ${appt.time}", fontSize = 12.sp)
                                Text("Modalidad: ${appt.type}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Text("Total: $${appt.price}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                if (appt.status != "Rechazada") {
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
                                                .testTag("chat_doctor_button_${appt.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Chat,
                                                contentDescription = "Chat",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Chat con Médico", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }

                                        if (appt.type == "Domicilio" && (appt.status == "Aceptada" || appt.isEnCamino)) {
                                            Button(
                                                onClick = { viewModel.activeChatAppointment.value = appt },
                                                colors = ButtonDefaults.buttonColors(containerColor = ThemeOrange600),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("track_doctor_button_${appt.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.LocationOn,
                                                    contentDescription = "GPS",
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Seguir GPS", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                if (appt.status == "Completada") {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Button(
                                        onClick = { viewModel.payAppointment(appt.id) },
                                        modifier = Modifier.fillMaxWidth().testTag("pay_appointment_${appt.id}")
                                    ) {
                                        Text("Proceder a Pagar con Tarjeta")
                                    }
                                }

                                if (appt.status == "Pagada") {
                                    if (appt.doctorRating == 0f) {
                                        if (!showRatingSection) {
                                            Button(
                                                onClick = { showRatingSection = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = MedicalSecondary),
                                                modifier = Modifier.fillMaxWidth().testTag("rate_doctor_trigger_${appt.id}")
                                            ) {
                                                Text("Calificar Médico")
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Califica al Especialista:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                (1..5).forEach { star ->
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = "Star",
                                                        tint = if (rateStars >= star) MedicalYellowRating else Color.LightGray,
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clickable { rateStars = star.toFloat() }
                                                    )
                                                }
                                            }
                                            OutlinedTextField(
                                                value = rateComment,
                                                onValueChange = { rateComment = it },
                                                label = { Text("Comentario (Público)") },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Button(
                                                onClick = {
                                                    viewModel.rateDoctor(appt.id, rateStars, rateComment)
                                                    showRatingSection = false
                                                },
                                                modifier = Modifier.fillMaxWidth().testTag("submit_rating_${appt.id}")
                                            ) {
                                                Text("Enviar Calificación")
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Tu Calificación: ", fontSize = 12.sp)
                                            Icon(Icons.Default.Star, contentDescription = "*", tint = MedicalYellowRating, modifier = Modifier.size(16.dp))
                                            Text("${appt.doctorRating} - ${appt.doctorComment}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Medicine Delivery Tab
            if (orders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No registras pedidos aún", color = Color.Gray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(orders) { order ->
                        var showRatingSection by remember { mutableStateOf(false) }
                        var rateStars by remember { mutableStateOf(5f) }
                        var rateComment by remember { mutableStateOf("") }

                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Pedido de Medicinas #${order.id}", fontWeight = FontWeight.Bold)
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                when (order.status) {
                                                    "Entregado" -> Color(0xFFE8F5E9)
                                                    "En_Camino" -> Color(0xFFFFF9C4)
                                                    "Despachando" -> Color(0xFFE3F2FD)
                                                    "Pendiente_Receta" -> Color(0xFFFFEBEE)
                                                    else -> Color(0xFFECEFF1)
                                                },
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            order.status,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (order.status) {
                                                "Entregado" -> Color(0xFF2E7D32)
                                                "En_Camino" -> Color(0xFFF57F17)
                                                "Despachando" -> MedicalPrimary
                                                "Pendiente_Receta" -> Color(0xFFC62828)
                                                else -> Color.DarkGray
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Total: $${order.totalPrice}", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text("Receta Estado: ${order.prescriptionStatus}", fontSize = 12.sp)

                                if (order.status == "En_Camino") {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Seguimiento del Motorizado en Quito (En tiempo real):", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    
                                    // Simulated Map Canvas showing Quito location tracking
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFFE0F7FA))
                                    ) {
                                        Canvas(modifier = Modifier.fillMaxSize()) {
                                            // Draw urban grid (Quito streets)
                                            val w = size.width
                                            val h = size.height
                                            
                                            // Draw roads
                                            drawLine(Color.White, Offset(0f, h*0.3f), Offset(w, h*0.3f), strokeWidth = 12f)
                                            drawLine(Color.White, Offset(0f, h*0.7f), Offset(w, h*0.7f), strokeWidth = 12f)
                                            drawLine(Color.White, Offset(w*0.3f, 0f), Offset(w*0.3f, h), strokeWidth = 12f)
                                            drawLine(Color.White, Offset(w*0.7f, 0f), Offset(w*0.7f, h), strokeWidth = 12f)

                                            // Draw Pharmacy (Start)
                                            drawCircle(MedicalSecondary, radius = 12f, center = Offset(w*0.3f, h*0.3f))
                                            // Draw Patient Home (End)
                                            drawCircle(Color(0xFF2E7D32), radius = 12f, center = Offset(w*0.7f, h*0.7f))

                                            // Trajectory line
                                            val riderX = w*0.3f + (w*0.7f - w*0.3f) * viewModel.simulationProgress.value
                                            val riderY = h*0.3f + (h*0.7f - h*0.3f) * viewModel.simulationProgress.value
                                            
                                            drawLine(
                                                color = Color.Gray,
                                                start = Offset(w*0.3f, h*0.3f),
                                                end = Offset(w*0.7f, h*0.7f),
                                                strokeWidth = 4f,
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                                            )

                                            // Rider circle dot
                                            drawCircle(MedicalPrimary, radius = 16f, center = Offset(riderX, riderY))
                                            drawCircle(Color.White, radius = 6f, center = Offset(riderX, riderY))
                                        }

                                        // Labels overlay
                                        Text("Plaza Foch (Fybeca)", fontSize = 8.sp, color = Color.Gray, modifier = Modifier.align(Alignment.TopStart).padding(8.dp))
                                        Text("Tu Casa (Quito)", fontSize = 8.sp, color = Color.Gray, modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp))
                                        Text("REPARTIDOR EN CAMINO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = MedicalPrimary, modifier = Modifier.align(Alignment.TopCenter).padding(8.dp))
                                    }
                                    
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Simulación: Av. 10 de Agosto -> Av. Patria -> Av. Amazonas", fontSize = 10.sp, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                }

                                if (order.status == "Entregado") {
                                    if (order.driverRating == 0f) {
                                        if (!showRatingSection) {
                                            Button(
                                                onClick = { showRatingSection = true },
                                                colors = ButtonDefaults.buttonColors(containerColor = MedicalSecondary),
                                                modifier = Modifier.fillMaxWidth().testTag("rate_driver_trigger_${order.id}")
                                            ) {
                                                Text("Calificar Repartidor")
                                            }
                                        } else {
                                            Spacer(modifier = Modifier.height(8.dp))
                                            Text("Califica la entrega de tu repartidor:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                (1..5).forEach { star ->
                                                    Icon(
                                                        imageVector = Icons.Default.Star,
                                                        contentDescription = "Star",
                                                        tint = if (rateStars >= star) MedicalYellowRating else Color.LightGray,
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clickable { rateStars = star.toFloat() }
                                                    )
                                                }
                                            }
                                            OutlinedTextField(
                                                value = rateComment,
                                                onValueChange = { rateComment = it },
                                                label = { Text("Comentario (Público)") },
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Button(
                                                onClick = {
                                                    viewModel.rateDriver(order.id, rateStars, rateComment)
                                                    showRatingSection = false
                                                },
                                                modifier = Modifier.fillMaxWidth().testTag("submit_driver_rating_${order.id}")
                                            ) {
                                                Text("Enviar Calificación")
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Calificación Repartidor: ", fontSize = 12.sp)
                                            Icon(Icons.Default.Star, contentDescription = "*", tint = MedicalYellowRating, modifier = Modifier.size(16.dp))
                                            Text("${order.driverRating} - ${order.driverComment}", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
