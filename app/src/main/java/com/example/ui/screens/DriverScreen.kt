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
import com.example.data.entities.DeliveryOrder
import com.example.ui.theme.*
import com.example.ui.viewmodel.MediExpressViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DriverScreen(
    viewModel: MediExpressViewModel,
    modifier: Modifier = Modifier
) {
    val driverProfile by viewModel.activeDriverProfile.collectAsStateWithLifecycle()
    val orders by viewModel.deliveryOrders.collectAsStateWithLifecycle()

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
                                    .background(ThemeOrange100, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.TwoWheeler,
                                    contentDescription = "MediExpress Repartidor Icon",
                                    tint = ThemeOrange600,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "MediExpress Repartidor",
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
                                        tint = ThemeOrange600,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Zona: Quito Metropolitano",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = ThemeSlate500
                                    )
                                }
                            }
                        }
                        
                        // Emergency police alert button
                        IconButton(
                            onClick = { viewModel.triggerPoliceAlert("Repartidor", "Quito Centro, El Ejido") },
                            modifier = Modifier.testTag("driver_police_panic").size(36.dp)
                        ) {
                            Icon(Icons.Default.Emergency, contentDescription = "Pánico Policía", tint = MedicalEmergency)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Welcome & vehicle / status info badge
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ThemeOrange100, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Repartidor: ${driverProfile?.name ?: "Motorizado No Registrado"}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemeOrange600,
                            modifier = Modifier.padding(horizontal = 4.dp).weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .background(ThemeEmerald100, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "ACTIVO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = ThemeEmerald600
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
            if (driverProfile == null) {
                DriverRegistrationScreen(viewModel)
            } else if (driverProfile?.isVerified == false) {
                DriverPendingVerificationScreen(viewModel, driverProfile?.name ?: "")
            } else {
                DriverActiveDashboard(viewModel, driverProfile!!, orders)
            }
        }
    }
}

@Composable
fun DriverRegistrationScreen(viewModel: MediExpressViewModel) {
    var name by remember { mutableStateOf("") }
    var license by remember { mutableStateOf("") }
    var vehiclePhoto by remember { mutableStateOf("") }
    var idCard by remember { mutableStateOf("") }
    var vehicleType by remember { mutableStateOf("Moto") } // "Moto" or "Auto"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.DeliveryDining,
            contentDescription = "Rider",
            tint = MedicalPrimary,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Registro de Repartidor MediExpress",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MedicalTertiary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Para entrar debes subir licencia, foto del vehículo, cédula de identidad y no tener antecedentes penales.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre Completo") },
            modifier = Modifier.fillMaxWidth().testTag("driver_name_register")
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = license,
            onValueChange = { license = it },
            label = { Text("Licencia de Conducir") },
            placeholder = { Text("Tipo A / Tipo B") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = vehiclePhoto,
            onValueChange = { vehiclePhoto = it },
            label = { Text("Detalles del Vehículo (Placa / Color)") },
            placeholder = { Text("Moto Shineray Negra - M-123456") },
            modifier = Modifier.fillMaxWidth().testTag("driver_vehicle_register")
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = idCard,
            onValueChange = { idCard = it },
            label = { Text("Cédula de Identidad") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Tipo de Vehículo:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Row {
                val types = listOf("Moto", "Auto")
                types.forEach { type ->
                    Box(
                        modifier = Modifier
                            .background(
                                if (vehicleType == type) MedicalPrimary else Color.LightGray,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { vehicleType = type }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(type, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (name.isEmpty() || vehiclePhoto.isEmpty() || idCard.isEmpty()) {
                    viewModel.showMessage("Ingresa tus datos completos para el análisis judicial.")
                    return@Button
                }
                viewModel.registerDriver(name, license, vehiclePhoto, idCard, vehicleType)
            },
            modifier = Modifier.fillMaxWidth().testTag("driver_register_submit"),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
        ) {
            Icon(Icons.Default.UploadFile, contentDescription = "Upload")
            Spacer(modifier = Modifier.width(6.dp))
            Text("Enviar Documentos Judiciales (Fiscalía)")
        }
    }
}

@Composable
fun DriverPendingVerificationScreen(viewModel: MediExpressViewModel, name: String) {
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
            text = "Análisis de Antecedentes Penales...",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MedicalPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Estimado $name, estamos comprobando en tiempo real con la base de datos de la Policía Nacional y Fiscalía de Quito que no registres antecedentes delictivos, garantizando la seguridad de nuestros pacientes.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Esto tomará unos segundos en el sandbox de prueba...",
            fontSize = 11.sp,
            color = Color.LightGray
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
            onClick = { viewModel.logout() },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("driver_verification_logout_button")
        ) {
            Icon(Icons.Default.ExitToApp, contentDescription = "Salir", tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cerrar Sesión")
        }
    }
}

@Composable
fun DriverActiveDashboard(
    viewModel: MediExpressViewModel,
    profile: com.example.data.entities.DriverProfile,
    orders: List<DeliveryOrder>
) {
    // Show orders dispatched to this driver or pending assignment
    val activeDeliveries = orders.filter { it.driverId == profile.id && it.status == "En_Camino" }
    val dispatchRequests = orders.filter { it.driverId == null && it.status == "Despachando" }
    val historicDeliveries = orders.filter { it.driverId == profile.id && it.status == "Entregado" && it.patientRating == 0f }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Driver reputation and metadata
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MedicalLightBlue)) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Reputación de Conductor", fontSize = 12.sp, color = MedicalTertiary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Default.Star, contentDescription = "*", tint = MedicalYellowRating, modifier = Modifier.size(24.dp))
                            Text("${profile.rating}", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = MedicalTertiary)
                            Text("(${profile.ratingCount} viajes)", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .background(MedicalSecondary, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(profile.vehicleType, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }

        // Settings Card with Logout
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Settings, contentDescription = "Config", tint = MedicalPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ajustes de Conductor", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Button(
                        onClick = { viewModel.logout() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.fillMaxWidth().testTag("driver_logout_button")
                    ) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Salir", tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Cerrar Sesión")
                    }
                }
            }
        }

        // Active delivery route simulation
        if (activeDeliveries.isNotEmpty()) {
            item {
                Text("Entregas Activas (En Curso)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MedicalSecondary)
            }

            items(activeDeliveries) { delivery ->
                val isSimulating by viewModel.isSimulationRunning.collectAsStateWithLifecycle()

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(2.dp, MedicalSecondary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Pedido #${delivery.id}", fontWeight = FontWeight.Bold)
                            Text("Valor Total: $${delivery.totalPrice}", fontWeight = FontWeight.Bold, color = MedicalPrimary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Pharmacy: Fybeca Plaza Foch", fontSize = 12.sp, color = Color.Gray)
                        Text("Destino: Carlos Andrade (Av. Amazonas y Patria, Quito)", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isSimulating) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Simulando Trayectoria de Delivery en Quito...", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MedicalPrimary)
                                LinearProgressIndicator(
                                    progress = { viewModel.simulationProgress.value },
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MedicalPrimary
                                )
                                Text("Progreso: ${(viewModel.simulationProgress.value * 100).toInt()}% completo", fontSize = 10.sp, color = Color.Gray)
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.completeDeliveryManually(delivery.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Entregado Manual", color = Color.DarkGray)
                                }
                                Button(
                                    onClick = { viewModel.startDeliverySimulation(delivery.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MedicalSecondary),
                                    modifier = Modifier.weight(1.5f).testTag("start_simulation_${delivery.id}")
                                ) {
                                    Icon(Icons.Default.Navigation, contentDescription = "Sim")
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Simular Trayecto GPS")
                                }
                            }
                        }
                    }
                }
            }
        }

        // Available deliveries in Quito
        item {
            Text("Pedidos Disponibles para Entrega (Despacho)", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MedicalTertiary)
        }

        if (dispatchRequests.isEmpty()) {
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Box(modifier = Modifier.padding(24.dp).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text("No hay pedidos de farmacias locales esperando motorizado.", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
        } else {
            items(dispatchRequests) { request ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Pedido #${request.id} listo para retirar", fontWeight = FontWeight.Bold)
                            Text("$${request.totalPrice}", fontWeight = FontWeight.Bold, color = MedicalPrimary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Farmacia Origen: Fybeca (Plaza Foch)", fontSize = 12.sp, color = Color.Gray)
                        Text("Destinatario: Carlos Andrade (Av. Amazonas y Patria)", fontSize = 12.sp)

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.dispatchOrder(request.id, profile.id) },
                            modifier = Modifier.fillMaxWidth().testTag("accept_delivery_request_${request.id}"),
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
                        ) {
                            Text("Aceptar e Ir a Retirar Medicinas")
                        }
                    }
                }
            }
        }

        // Rating patient
        if (historicDeliveries.isNotEmpty()) {
            item {
                Text("Calificar Clientes Atendidos", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MedicalTertiary)
            }

            items(historicDeliveries) { del ->
                var rateStars by remember { mutableStateOf(5f) }
                var comment by remember { mutableStateOf("") }

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Entrega de Medicinas #${del.id} Realizada", fontWeight = FontWeight.Bold)
                        Text("Cliente: Carlos Andrade", fontSize = 12.sp, color = Color.Gray)

                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Califica al Cliente (Histórico de entrega seguro):", fontSize = 11.sp)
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
                            label = { Text("Comentario de entrega") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.ratePatientForDelivery(del.id, rateStars, comment) },
                            modifier = Modifier.fillMaxWidth().testTag("driver_rate_patient_${del.id}")
                        ) {
                            Text("Enviar Calificación de Cliente")
                        }
                    }
                }
            }
        }
    }
}
