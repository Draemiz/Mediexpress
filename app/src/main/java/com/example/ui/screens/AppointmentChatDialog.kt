package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.Appointment
import com.example.data.entities.ChatMessage
import com.example.ui.theme.*
import com.example.ui.viewmodel.MediExpressViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppointmentChatDialog(
    viewModel: MediExpressViewModel,
    onDismiss: () -> Unit
) {
    val activeChatAppt by viewModel.activeChatAppointment.collectAsStateWithLifecycle()
    val messages by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    
    val doctorLat by viewModel.simulatedDoctorLatitude.collectAsStateWithLifecycle()
    val doctorLng by viewModel.simulatedDoctorLongitude.collectAsStateWithLifecycle()
    val isDoctorSimulating by viewModel.isDoctorSimulationRunning.collectAsStateWithLifecycle()
    val doctorProgress by viewModel.doctorSimulationProgress.collectAsStateWithLifecycle()

    if (activeChatAppt == null) return

    val appt = activeChatAppt!!
    var messageText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    // Scroll to bottom when messages list size changes
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Consulta #${appt.id} • ${appt.type}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MedicalTertiary
                            )
                            Text(
                                text = "Estado: ${appt.status} • ${if (appt.isEnCamino) "En Camino" else "Establecido"}",
                                fontSize = 12.sp,
                                color = if (appt.isEnCamino) ThemeOrange600 else ThemeSlate500,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("chat_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = "Volver",
                                tint = MedicalPrimary
                            )
                        }
                    },
                    actions = {
                        // Display clean panic / alert if needed, or status indicator
                        Box(
                            modifier = Modifier
                                .padding(end = 12.dp)
                                .size(10.dp)
                                .background(
                                    if (appt.isEnCamino) ThemeOrange600 else ThemeEmerald600,
                                    CircleShape
                                )
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.border(0.5.dp, MedicalGrayBorder)
                )

                // GPS Route / Tracking Map container if is Home Visit & En Camino
                if (appt.type == "Domicilio" && (appt.isEnCamino || isDoctorSimulating)) {
                    GPSTrackingMapSection(
                        doctorLat = doctorLat,
                        doctorLng = doctorLng,
                        isSimulating = isDoctorSimulating,
                        progress = doctorProgress
                    )
                }

                // Chat Messages List
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ThemeSky50),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Safe",
                                    tint = MedicalPrimary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Chat de Consulta Protegido",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MedicalTertiary
                                )
                                Text(
                                    text = "Los mensajes enviados aquí son confidenciales y solo accesibles por ti y tu médico tratante.",
                                    fontSize = 11.sp,
                                    color = ThemeSlate500,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }
                    }

                    items(messages) { msg ->
                        // Check if current message is sent by current user role
                        val isOutgoing = if (currentRole == "Patient") {
                            !msg.senderId.startsWith("doctor_")
                        } else {
                            msg.senderId.startsWith("doctor_")
                        }

                        MessageBubble(msg = msg, isOutgoing = isOutgoing)
                    }
                }

                // Message Input Area
                Surface(
                    tonalElevation = 8.dp,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.5.dp, MedicalGrayBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .imePadding(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = messageText,
                            onValueChange = { messageText = it },
                            placeholder = { Text("Escribe un mensaje...", fontSize = 14.sp) },
                            maxLines = 3,
                            shape = RoundedCornerShape(24.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MedicalPrimary,
                                unfocusedBorderColor = MedicalGrayBorder,
                                focusedContainerColor = ThemeSky50,
                                unfocusedContainerColor = ThemeSky50
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_input_field"),
                            trailingIcon = {
                                if (messageText.isNotEmpty()) {
                                    IconButton(
                                        onClick = { messageText = "" },
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Borrar",
                                            tint = Color.Gray,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        )

                        FloatingActionButton(
                            onClick = {
                                if (messageText.isNotBlank()) {
                                    viewModel.sendChatMessage(messageText)
                                    messageText = ""
                                }
                            },
                            containerColor = MedicalPrimary,
                            contentColor = Color.White,
                            shape = CircleShape,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("chat_send_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Enviar",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MessageBubble(msg: ChatMessage, isOutgoing: Boolean) {
    val alignment = if (isOutgoing) Alignment.End else Alignment.Start
    val bubbleColor = if (isOutgoing) MedicalPrimary else Color(0xFFF1F5F9)
    val textColor = if (isOutgoing) Color.White else MedicalOnSurface
    val shape = if (isOutgoing) {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 2.dp)
    } else {
        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalAlignment = alignment
    ) {
        // Sender name (only if incoming)
        if (!isOutgoing) {
            Text(
                text = msg.senderName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ThemeSlate600,
                modifier = Modifier.padding(start = 6.dp, bottom = 2.dp)
            )
        }

        Box(
            modifier = Modifier
                .clip(shape)
                .background(bubbleColor)
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .widthIn(max = 280.dp)
        ) {
            Column {
                Text(
                    text = msg.message,
                    color = textColor,
                    fontSize = 14.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(2.dp))
                val timeString = remember(msg.timestamp) {
                    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
                    sdf.format(Date(msg.timestamp))
                }
                Text(
                    text = timeString,
                    fontSize = 9.sp,
                    color = if (isOutgoing) Color(0xFFE0F2FE) else Color.Gray,
                    textAlign = TextAlign.End,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
fun GPSTrackingMapSection(
    doctorLat: Double,
    doctorLng: Double,
    isSimulating: Boolean,
    progress: Float
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 8f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_scale"
    )
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_alpha"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MedicalGrayBorder),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Label & ETA Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Car",
                        tint = ThemeOrange600,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Médico en Camino (Ubicación GPS)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MedicalTertiary
                    )
                }

                Box(
                    modifier = Modifier
                        .background(ThemeOrange100, RoundedCornerShape(6.dp))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (progress >= 1f) "¡LLEGÓ!" else "ETA: ${((1f - progress) * 10).toInt().coerceAtLeast(1)} min",
                        color = ThemeOrange600,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // The Map Canvas Simulator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE2E8F0)) // Light map base
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Doctor Office Location (Top Right-ish)
                    val officeX = w * 0.75f
                    val officeY = h * 0.25f

                    // Patient Home Location (Bottom Left-ish)
                    val homeX = w * 0.25f
                    val homeY = h * 0.75f

                    // Draw simulated street grid background
                    // Draw horizontal streets
                    drawRect(Color(0xFFCBD5E1), Offset(0f, h * 0.25f), size = androidx.compose.ui.geometry.Size(w, 8.dp.toPx()))
                    drawRect(Color(0xFFCBD5E1), Offset(0f, h * 0.5f), size = androidx.compose.ui.geometry.Size(w, 8.dp.toPx()))
                    drawRect(Color(0xFFCBD5E1), Offset(0f, h * 0.75f), size = androidx.compose.ui.geometry.Size(w, 8.dp.toPx()))
                    
                    // Draw vertical streets
                    drawRect(Color(0xFFCBD5E1), Offset(w * 0.25f, 0f), size = androidx.compose.ui.geometry.Size(8.dp.toPx(), h))
                    drawRect(Color(0xFFCBD5E1), Offset(w * 0.5f, 0f), size = androidx.compose.ui.geometry.Size(8.dp.toPx(), h))
                    drawRect(Color(0xFFCBD5E1), Offset(w * 0.75f, 0f), size = androidx.compose.ui.geometry.Size(8.dp.toPx(), h))

                    // Draw route dotted path line
                    drawLine(
                        color = ThemeIndigo600,
                        start = Offset(officeX, officeY),
                        end = Offset(homeX, homeY),
                        strokeWidth = 4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
                    )

                    // Draw Patient Home Marker (Goal)
                    drawCircle(
                        color = MedicalPrimary,
                        center = Offset(homeX, homeY),
                        radius = 10.dp.toPx()
                    )
                    drawCircle(
                        color = Color.White,
                        center = Offset(homeX, homeY),
                        radius = 5.dp.toPx()
                    )

                    // Current Doctor Location interpolated
                    val docX = officeX + (homeX - officeX) * progress
                    val docY = officeY + (homeY - officeY) * progress

                    // Draw Pulsating Radar Wave around Doctor Marker
                    if (progress < 1f) {
                        drawCircle(
                            color = ThemeOrange600.copy(alpha = pulseAlpha),
                            center = Offset(docX, docY),
                            radius = pulseScale.dp.toPx(),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    // Draw Doctor vehicle/marker
                    drawCircle(
                        color = ThemeOrange600,
                        center = Offset(docX, docY),
                        radius = 8.dp.toPx()
                    )
                    drawCircle(
                        color = Color.White,
                        center = Offset(docX, docY),
                        radius = 3.dp.toPx()
                    )
                }

                // Small Text tags inside the Map
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text("Consultorio", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MedicalTertiary)
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text("Tu Casa", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MedicalPrimary)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sub-metrics Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val dist = remember(progress) {
                    String.format(Locale.getDefault(), "%.1f", ((1f - progress) * 2.4).coerceAtLeast(0.0))
                }
                Text(
                    text = "Distancia: $dist km • Vel: 38 km/h",
                    fontSize = 12.sp,
                    color = ThemeSlate600,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = if (progress >= 1f) "¡Ha llegado!" else "Ubicación: Av. Amazonas y Foch",
                    fontSize = 11.sp,
                    color = if (progress >= 1f) ThemeEmerald600 else ThemeSlate500,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
