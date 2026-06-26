package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.DeliveryOrder
import com.example.data.entities.PharmacyProfile
import com.example.data.entities.ProductEntity
import com.example.ui.theme.*
import com.example.ui.viewmodel.MediExpressViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PharmacyScreen(
    viewModel: MediExpressViewModel,
    modifier: Modifier = Modifier
) {
    val activePharmacyId by viewModel.activePharmacyId.collectAsStateWithLifecycle()
    val pharmacies by viewModel.pharmacies.collectAsStateWithLifecycle()
    val products by viewModel.allProducts.collectAsStateWithLifecycle()
    val orders by viewModel.deliveryOrders.collectAsStateWithLifecycle()

    val currentPharmacy = pharmacies.find { it.id == activePharmacyId }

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
                                    .background(ThemeEmerald100, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocalPharmacy,
                                    contentDescription = "MediExpress Farmacia Icon",
                                    tint = ThemeEmerald600,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "MediExpress Farmacia",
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
                                        tint = ThemeEmerald600,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Sede: Quito Norte",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = ThemeSlate500
                                    )
                                }
                            }
                        }
                        
                        // Status light and Logout Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(ThemeEmerald600, CircleShape)
                                )
                                Text(
                                    text = "Abierto",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ThemeEmerald600
                                )
                            }

                            IconButton(
                                onClick = { viewModel.logout() },
                                modifier = Modifier
                                    .size(32.dp)
                                    .testTag("pharmacy_logout_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ExitToApp,
                                    contentDescription = "Cerrar Sesión",
                                    tint = Color.Red,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Welcome & Pharmacy name / verification status badge
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ThemeEmerald100, RoundedCornerShape(14.dp))
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Establecimiento: ${currentPharmacy?.name ?: "Negocio Sin Registrar"}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ThemeEmerald600,
                            modifier = Modifier.padding(horizontal = 4.dp).weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .background(ThemeEmerald600, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "VERIFICADO",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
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
            if (currentPharmacy == null) {
                PharmacyAccessRequestScreen(viewModel)
            } else if (!currentPharmacy.isVerified) {
                PharmacyPendingVerificationScreen(currentPharmacy.name, currentPharmacy.email)
            } else {
                PharmacyActiveDashboard(viewModel, currentPharmacy, products, orders)
            }
        }
    }
}

@Composable
fun PharmacyAccessRequestScreen(viewModel: MediExpressViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.Storefront,
            contentDescription = "Business",
            tint = MedicalPrimary,
            modifier = Modifier.size(72.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Solicitud de Acceso para Negocios y Farmacias",
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            color = MedicalTertiary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "Envía una solicitud para iniciar negociaciones. Una vez firmado el contrato, abriremos tu perfil comercial.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Nombre Comercial del Negocio") },
            placeholder = { Text("Farmacia San Benito Quito") },
            modifier = Modifier.fillMaxWidth().testTag("pharmacy_name_register")
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo de Contacto / Negociaciones") },
            placeholder = { Text("negocios@farmaciasbenito.com") },
            modifier = Modifier.fillMaxWidth().testTag("pharmacy_email_register")
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = address,
            onValueChange = { address = it },
            label = { Text("Ubicación Principal en Quito") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Teléfono Comercial") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (name.isEmpty() || email.isEmpty()) {
                    viewModel.showMessage("Por favor ingresa nombre y correo para enviar el contrato.")
                    return@Button
                }
                viewModel.requestPharmacyAccess(name, email, address, phone)
            },
            modifier = Modifier.fillMaxWidth().testTag("pharmacy_submit_negotiation"),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
        ) {
            Icon(Icons.Default.MailOutline, contentDescription = "Mail")
            Spacer(modifier = Modifier.width(6.dp))
            Text("Iniciar Negociaciones de Acceso")
        }
    }
}

@Composable
fun PharmacyPendingVerificationScreen(name: String, email: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = MedicalPrimary)
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "Contrato de Adhesión en Trámite...",
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = MedicalPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Hemos enviado las propuestas comerciales al correo $email para la farmacia '$name'.",
            fontSize = 13.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Una vez firmado digitalmente, se activará tu panel de administración.",
            fontSize = 11.sp,
            color = Color.LightGray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PharmacyActiveDashboard(
    viewModel: MediExpressViewModel,
    pharmacy: PharmacyProfile,
    products: List<ProductEntity>,
    orders: List<DeliveryOrder>
) {
    var selectedSection by remember { mutableStateOf("recetas") } // "recetas", "productos"

    val pharmacyProducts = products.filter { it.pharmacyId == pharmacy.id }
    val pharmacyOrders = orders.filter { it.pharmacyId == pharmacy.id }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Section tabs switcher
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { selectedSection = "recetas" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedSection == "recetas") MedicalPrimary else Color.LightGray
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Control Recetas / Pedidos")
            }
            Button(
                onClick = { selectedSection = "productos" },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedSection == "productos") MedicalPrimary else Color.LightGray
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Productos / Promociones")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedSection == "recetas") {
            Text(
                text = "Pedidos de Medicinas Recibidos",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MedicalTertiary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (pharmacyOrders.isEmpty()) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("No has recibido pedidos aún en Quito.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(pharmacyOrders) { order ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Pedido #${order.id}", fontWeight = FontWeight.Bold)
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                when (order.status) {
                                                    "Pendiente_Aprobacion_Receta" -> Color(0xFFFFF9C4)
                                                    "Despachando" -> Color(0xFFE3F2FD)
                                                    "En_Camino" -> Color(0xFFE0F2F1)
                                                    "Entregado" -> Color(0xFFE8F5E9)
                                                    else -> Color(0xFFFFEBEE)
                                                },
                                                RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            order.status,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = when (order.status) {
                                                "Pendiente_Aprobacion_Receta" -> Color(0xFFF57F17)
                                                "Despachando" -> MedicalPrimary
                                                "En_Camino" -> Color(0xFF00796B)
                                                "Entregado" -> Color(0xFF2E7D32)
                                                else -> Color(0xFFC62828)
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Destinatario: Carlos Andrade (Av. Amazonas y Patria)", fontSize = 12.sp)
                                Text("Monto total: $${order.totalPrice}", fontSize = 12.sp, fontWeight = FontWeight.Bold)

                                // Prescription inspection
                                if (order.prescriptionPhotoUrl != null) {
                                    Divider(modifier = Modifier.padding(vertical = 8.dp))
                                    Text("Verificación de Receta Médica:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MedicalEmergency)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Default.Image, contentDescription = "Rx Photo", tint = MedicalPrimary)
                                            Text(order.prescriptionPhotoUrl, fontSize = 11.sp, color = Color.Gray)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .background(Color(0xFFE1F5FE), RoundedCornerShape(4.dp))
                                                .border(1.dp, MedicalPrimary, RoundedCornerShape(4.dp))
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text("Receta: ${order.prescriptionStatus}", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MedicalPrimary)
                                        }
                                    }

                                    if (order.status == "Pendiente_Aprobacion_Receta") {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { viewModel.respondToPrescription(order.id, false) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFEBEE)),
                                                modifier = Modifier.weight(1f).testTag("reject_prescription_${order.id}")
                                            ) {
                                                Text("Falsa / Ilegible", color = Color(0xFFC62828), fontSize = 11.sp)
                                            }
                                            Button(
                                                onClick = { viewModel.respondToPrescription(order.id, true) },
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE8F5E9)),
                                                modifier = Modifier.weight(1f).testTag("approve_prescription_${order.id}")
                                            ) {
                                                Text("Aprobar Receta", color = Color(0xFF2E7D32), fontSize = 11.sp)
                                            }
                                        }
                                    }
                                }

                                // Delivery dispatch button
                                if (order.status == "Despachando") {
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text("Enviar Medicamentos con Repartidor de MediExpress:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = {
                                            // Assign a random rider for simulation
                                            viewModel.dispatchOrder(order.id, "driver_ramiro")
                                        },
                                        modifier = Modifier.fillMaxWidth().testTag("dispatch_rider_button_${order.id}"),
                                        colors = ButtonDefaults.buttonColors(containerColor = MedicalPrimary)
                                    ) {
                                        Icon(Icons.Default.DeliveryDining, contentDescription = "Rider")
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Asignar Motorizado y Despachar")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Products lists
            Text(
                "Mis Productos & Promociones Activas",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MedicalTertiary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(pharmacyProducts) { p ->
                    var showPromoDialog by remember { mutableStateOf(false) }
                    var promoText by remember { mutableStateOf(p.promotion ?: "") }
                    var currentPrice by remember { mutableStateOf(p.price.toString()) }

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
                                Row {
                                    Text("Precio: $${p.price}", fontWeight = FontWeight.Bold, color = MedicalPrimary)
                                    if (p.isRxRequired) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("(Rx)", color = Color.Red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                                Button(
                                    onClick = { showPromoDialog = true },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                    modifier = Modifier.testTag("manage_promo_button_${p.id}")
                                ) {
                                    Text("Gestionar", fontSize = 11.sp)
                                }
                            }
                        }
                    }

                    if (showPromoDialog) {
                        AlertDialog(
                            onDismissRequest = { showPromoDialog = false },
                            title = { Text("Gestionar Producto") },
                            text = {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Producto: ${p.name}", fontWeight = FontWeight.Bold)
                                    OutlinedTextField(
                                        value = currentPrice,
                                        onValueChange = { currentPrice = it },
                                        label = { Text("Precio de Venta ($)") }
                                    )
                                    OutlinedTextField(
                                        value = promoText,
                                        onValueChange = { promoText = it },
                                        label = { Text("Promoción Comercial (Ej: 15% OFF)") },
                                        placeholder = { Text("Dejar vacío para remover") }
                                    )
                                }
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        val parsedP = currentPrice.toDoubleOrNull() ?: p.price
                                        val updatedProd = p.copy(
                                            price = parsedP,
                                            promotion = if (promoText.isEmpty()) null else promoText
                                        )
                                        viewModel.saveProduct(updatedProd)
                                        showPromoDialog = false
                                    }
                                ) {
                                    Text("Actualizar")
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { showPromoDialog = false }) {
                                    Text("Cancelar")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}
