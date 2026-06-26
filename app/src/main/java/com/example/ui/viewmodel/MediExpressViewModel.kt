package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.entities.*
import com.example.data.repository.MediExpressRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MediExpressViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MediExpressRepository
    
    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        repository = MediExpressRepository(database.mediExpressDao())
        ensureDefaultData()
    }

    private fun ensureDefaultData() {
        viewModelScope.launch(Dispatchers.IO) {
            // 1. Patient Profile
            val patient = repository.getPatientProfileDirect("patient_default")
            if (patient == null) {
                repository.savePatientProfile(
                    PatientProfile(
                        id = "patient_default",
                        name = "Carlos Andrade",
                        phone = "+593 99 123 4567",
                        email = "carlos.andrade@gmail.com",
                        cedula = "1723456789",
                        address = "Av. Amazonas y Patria, Quito",
                        latitude = -0.1807,
                        longitude = -78.4678,
                        creditCardNum = "4242 •••• •••• 1234"
                    )
                )
            }

            // 2. Ensure Doctors
            if (repository.getDoctorProfileDirect("doctor_espinoza") == null) {
                repository.saveDoctorProfile(
                    DoctorProfile(
                        id = "doctor_espinoza",
                        name = "Dr. Sebastián Espinoza",
                        specialty = "Medicina General / Telemedicina",
                        price = 25.0,
                        licenseUrl = "LIC-MED-179354",
                        isVerified = true,
                        isTelemedicineAvailable = true,
                        isHomeAvailable = true,
                        latitude = -0.1762,
                        longitude = -78.4801,
                        rating = 4.9f,
                        ratingCount = 18
                    )
                )
            }
            if (repository.getDoctorProfileDirect("doctor_ponce") == null) {
                repository.saveDoctorProfile(
                    DoctorProfile(
                        id = "doctor_ponce",
                        name = "Dra. Gabriela Ponce",
                        specialty = "Pediatría / Consulta Domicilio",
                        price = 35.0,
                        licenseUrl = "LIC-MED-174829",
                        isVerified = true,
                        isTelemedicineAvailable = false,
                        isHomeAvailable = true,
                        latitude = -0.1852,
                        longitude = -78.4611,
                        rating = 4.8f,
                        ratingCount = 24
                    )
                )
            }
            if (repository.getDoctorProfileDirect("doctor_velez") == null) {
                repository.saveDoctorProfile(
                    DoctorProfile(
                        id = "doctor_velez",
                        name = "Dr. Alejandro Vélez",
                        specialty = "Cardiología / Telemedicina",
                        price = 45.0,
                        licenseUrl = "LIC-MED-163951",
                        isVerified = true,
                        isTelemedicineAvailable = true,
                        isHomeAvailable = false,
                        latitude = -0.1705,
                        longitude = -78.4682,
                        rating = 5.0f,
                        ratingCount = 15
                    )
                )
            }
            if (repository.getDoctorProfileDirect("doctor_teran") == null) {
                repository.saveDoctorProfile(
                    DoctorProfile(
                        id = "doctor_teran",
                        name = "Dra. Camila Terán",
                        specialty = "Veterinaria / Consulta Domicilio",
                        price = 20.0,
                        licenseUrl = "LIC-VET-185632",
                        isVerified = true,
                        isTelemedicineAvailable = true,
                        isHomeAvailable = true,
                        latitude = -0.1912,
                        longitude = -78.4725,
                        rating = 4.7f,
                        ratingCount = 9
                    )
                )
            }

            // 3. Ensure Drivers
            if (repository.getDriverProfileDirect("driver_ramiro") == null) {
                repository.saveDriverProfile(
                    DriverProfile(
                        id = "driver_ramiro",
                        name = "Ramiro Castro",
                        licenseUrl = "LIC-CON-092534",
                        vehiclePhotoUrl = "Moto Shineray Roja",
                        idCardUrl = "CI-1756482930",
                        cleanRecord = true,
                        isVerified = true,
                        currentLatitude = -0.1780,
                        currentLongitude = -78.4700,
                        vehicleType = "Moto",
                        rating = 4.8f,
                        ratingCount = 31
                    )
                )
            }
            if (repository.getDriverProfileDirect("driver_joseluis") == null) {
                repository.saveDriverProfile(
                    DriverProfile(
                        id = "driver_joseluis",
                        name = "José Luis Chimbo",
                        licenseUrl = "LIC-CON-095111",
                        vehiclePhotoUrl = "Chevrolet Spark Blanco",
                        idCardUrl = "CI-1729458291",
                        cleanRecord = true,
                        isVerified = true,
                        currentLatitude = -0.1820,
                        currentLongitude = -78.4650,
                        vehicleType = "Auto",
                        rating = 4.9f,
                        ratingCount = 14
                    )
                )
            }

            // 4. Ensure Pharmacies
            if (repository.getPharmacyProfileDirect("pharmacy_fybeca") == null) {
                repository.savePharmacyProfile(
                    PharmacyProfile(
                        id = "pharmacy_fybeca",
                        name = "Fybeca (Plaza Foch)",
                        email = "contacto@fybeca.com",
                        phone = "1800-392322",
                        address = "Av. Reina Victoria y Mariscal Foch",
                        latitude = -0.1825,
                        longitude = -78.4908,
                        isVerified = true
                    )
                )
            }
            if (repository.getPharmacyProfileDirect("pharmacy_sanasana") == null) {
                repository.savePharmacyProfile(
                    PharmacyProfile(
                        id = "pharmacy_sanasana",
                        name = "SanaSana (El Recreo)",
                        email = "recreo@sanasana.ec",
                        phone = "1800-726272",
                        address = "Av. Maldonado y El Recreo, Quito Sur",
                        latitude = -0.2520,
                        longitude = -78.5210,
                        isVerified = true
                    )
                )
            }
            if (repository.getPharmacyProfileDirect("pharmacy_comunitaria") == null) {
                repository.savePharmacyProfile(
                    PharmacyProfile(
                        id = "pharmacy_comunitaria",
                        name = "Farmacia Comunitaria Quito Centro",
                        email = "comunitaria@quito.gob.ec",
                        phone = "02-2394851",
                        address = "García Moreno y Chile (Centro Histórico)",
                        latitude = -0.2201,
                        longitude = -78.5121,
                        isVerified = true
                    )
                )
            }

            // 5. Ensure Products
            val productsList = repository.getAllProductsFlow().first()
            if (productsList.isEmpty()) {
                val rxProducts = listOf(
                    ProductEntity(
                        pharmacyId = "pharmacy_fybeca",
                        name = "Paracetamol 500mg",
                        price = 1.20,
                        description = "Analgésico y antipirético para el dolor de cabeza y fiebre.",
                        isRxRequired = false,
                        promotion = "10% OFF"
                    ),
                    ProductEntity(
                        pharmacyId = "pharmacy_fybeca",
                        name = "Amoxicilina 500mg",
                        price = 4.50,
                        description = "Antibiótico de amplio espectro. REQUIERE RECETA MÉDICA.",
                        isRxRequired = true
                    ),
                    ProductEntity(
                        pharmacyId = "pharmacy_fybeca",
                        name = "Inhalador Salbutamol",
                        price = 8.50,
                        description = "Broncodilatador de acción rápida para asma. REQUIERE RECETA.",
                        isRxRequired = true,
                        promotion = "5% OFF"
                    ),
                    ProductEntity(
                        pharmacyId = "pharmacy_sanasana",
                        name = "Ibuprofeno 400mg",
                        price = 1.95,
                        description = "Antiinflamatorio no esteroideo para calmar dolores corporales.",
                        isRxRequired = false,
                        promotion = "20% OFF"
                    ),
                    ProductEntity(
                        pharmacyId = "pharmacy_sanasana",
                        name = "Loratadina 10mg",
                        price = 3.20,
                        description = "Antihistamínico para alergias comunes y rinitis estacional.",
                        isRxRequired = false
                    ),
                    ProductEntity(
                        pharmacyId = "pharmacy_sanasana",
                        name = "Insulina Humana NPH 10ml",
                        price = 14.50,
                        description = "Suspensión inyectable para control glucémico. REQUIERE RECETA.",
                        isRxRequired = true,
                        promotion = "15% OFF"
                    ),
                    ProductEntity(
                        pharmacyId = "pharmacy_comunitaria",
                        name = "Paracetamol Genérico 500mg",
                        price = 0.80,
                        description = "Analgésico económico genérico.",
                        isRxRequired = false
                    ),
                    ProductEntity(
                        pharmacyId = "pharmacy_comunitaria",
                        name = "Amoxicilina Genérica 500mg",
                        price = 2.90,
                        description = "Antibiótico genérico accesible. REQUIERE RECETA.",
                        isRxRequired = true
                    )
                )
                for (p in rxProducts) {
                    repository.saveProduct(p)
                }
            }

            // 6. Ensure Family Members
            val familyList = repository.getFamilyMembersFlow("patient_default").first()
            if (familyList.isEmpty()) {
                repository.saveFamilyMember(
                    FamilyMember(
                        patientId = "patient_default",
                        name = "Sofi Andrade",
                        category = "Hijo",
                        age = 8,
                        details = "Alergia a la penicilina, asma leve"
                    )
                )
                repository.saveFamilyMember(
                    FamilyMember(
                        patientId = "patient_default",
                        name = "Abuela María",
                        category = "Adulto Mayor",
                        age = 78,
                        details = "Hipertensión arterial, movilidad reducida"
                    )
                )
                repository.saveFamilyMember(
                    FamilyMember(
                        patientId = "patient_default",
                        name = "Ranger",
                        category = "Mascota",
                        age = 3,
                        details = "Golden Retriever. Al día con vacunas"
                    )
                )
            }

            // 7. Ensure Default Appointments (Alerts) for the Doctors
            val appointmentList = repository.getAllAppointmentsFlow().first()
            if (appointmentList.isEmpty()) {
                val currentFamilyList = repository.getFamilyMembersFlow("patient_default").first()
                val sofiId = currentFamilyList.find { it.name.contains("Sofi") }?.id
                val abuelaId = currentFamilyList.find { it.name.contains("María") }?.id

                repository.saveAppointment(
                    Appointment(
                        patientId = "patient_default",
                        doctorId = "doctor_espinoza",
                        type = "Telemedicina",
                        date = "2026-06-26",
                        time = "10:30",
                        price = 25.0,
                        status = "Pendiente"
                    )
                )
                repository.saveAppointment(
                    Appointment(
                        patientId = "patient_default",
                        doctorId = "doctor_espinoza",
                        familyMemberId = sofiId,
                        type = "Domicilio",
                        date = "2026-06-26",
                        time = "15:00",
                        price = 25.0,
                        status = "Pendiente"
                    )
                )
                repository.saveAppointment(
                    Appointment(
                        patientId = "patient_default",
                        doctorId = "doctor_ponce",
                        familyMemberId = abuelaId,
                        type = "Domicilio",
                        date = "2026-06-27",
                        time = "09:00",
                        price = 35.0,
                        status = "Pendiente"
                    )
                )
            }
        }
    }

    // Role Switching ("Patient", "Doctor", "Driver", "Pharmacy")
    val currentRole = MutableStateFlow("Patient")
    val isLoggedIn = MutableStateFlow(false)

    fun logout() {
        isLoggedIn.value = false
        showMessage("Sesión cerrada correctamente")
    }

    // Active Ids for Simulation
    val activePatientId = MutableStateFlow("patient_default")
    val activeDoctorId = MutableStateFlow("doctor_espinoza")
    val activeDriverId = MutableStateFlow("driver_ramiro")
    val activePharmacyId = MutableStateFlow("pharmacy_fybeca")

    // Flows from Repository
    val patientProfile = activePatientId.flatMapLatest { id ->
        repository.getPatientProfileFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val familyMembers = activePatientId.flatMapLatest { id ->
        repository.getFamilyMembersFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val doctors = repository.getAllDoctorsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeDoctorProfile = activeDoctorId.flatMapLatest { id ->
        repository.getDoctorProfileFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val drivers = repository.getAllDriversFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeDriverProfile = activeDriverId.flatMapLatest { id ->
        repository.getDriverProfileFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val pharmacies = repository.getAllPharmaciesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allProducts = repository.getAllProductsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val appointments = repository.getAllAppointmentsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val deliveryOrders = repository.getAllDeliveryOrdersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val patientMedicalRecords = activePatientId.flatMapLatest { id ->
        repository.getPatientMedicalRecordsFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active Navigation / Selected States
    val selectedDoctorForBooking = MutableStateFlow<DoctorProfile?>(null)
    val cart = MutableStateFlow<Map<Int, Int>>(emptyMap()) // ProductId -> Qty
    val selectedPharmacyForMedication = MutableStateFlow<PharmacyProfile?>(null)

    // Prescription Photo Simulation (Base64 or mock string)
    val uploadedPrescriptionUri = MutableStateFlow<String?>(null)

    // Panic / Alert States
    val isPoliceAlertActive = MutableStateFlow(false)
    val isAmbulanceAlertActive = MutableStateFlow(false)
    val alertSenderRole = MutableStateFlow("") // "Doctor" or "Driver"
    val alertLocation = MutableStateFlow("Quito, Av. Amazonas")

    // Driver Trajectory Simulation
    val simulatedDriverLatitude = MutableStateFlow(-0.1825) // Starts at Pharmacy (e.g. Fybeca Foch)
    val simulatedDriverLongitude = MutableStateFlow(-78.4908)
    val simulationProgress = MutableStateFlow(0f) // 0 to 1
    val isSimulationRunning = MutableStateFlow(false)
    val trackingOrderId = MutableStateFlow<Int?>(null)

    // Doctor GPS Simulation on Home Visits
    val simulatedDoctorLatitude = MutableStateFlow(-0.1750)
    val simulatedDoctorLongitude = MutableStateFlow(-78.4750)
    val isDoctorSimulationRunning = MutableStateFlow(false)
    val doctorSimulationProgress = MutableStateFlow(0f)
    val trackingAppointmentId = MutableStateFlow<Int?>(null)

    // Chat states
    val activeChatAppointment = MutableStateFlow<Appointment?>(null)

    val activeChatMessages = activeChatAppointment.flatMapLatest { appt ->
        if (appt != null) {
            repository.getChatMessagesFlow(appt.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation and Tab States
    val patientActiveTab = MutableStateFlow("inicio")
    val patientHistorialSubTab = MutableStateFlow("citas")

    // Toast/Alert message
    val snackbarMessage = MutableSharedFlow<String>()

    fun showMessage(msg: String) {
        viewModelScope.launch {
            snackbarMessage.emit(msg)
        }
    }

    // Role Registration / Actions
    fun registerPatient(name: String, cedula: String, phone: String, email: String, address: String, creditCard: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val patient = PatientProfile(
                id = "patient_default",
                name = name,
                phone = phone,
                email = email,
                cedula = cedula,
                address = address,
                creditCardNum = creditCard
            )
            repository.savePatientProfile(patient)
            showMessage("Perfil de paciente actualizado con éxito")
        }
    }

    fun addFamilyMember(name: String, category: String, age: Int, details: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val member = FamilyMember(
                patientId = activePatientId.value,
                name = name,
                category = category,
                age = age,
                details = details
            )
            repository.saveFamilyMember(member)
            showMessage("Familiar '$name' registrado")
        }
    }

    fun deleteFamilyMember(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteFamilyMember(id)
            showMessage("Familiar removido")
        }
    }

    // Doctor verification and setup
    fun registerDoctor(name: String, specialty: String, price: Double, licenseNo: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val customId = "doctor_" + name.lowercase().replace(" ", "_")
            val newDoctor = DoctorProfile(
                id = customId,
                name = name,
                specialty = specialty,
                price = price,
                licenseUrl = licenseNo,
                isVerified = false, // Must be verified
                isTelemedicineAvailable = true,
                isHomeAvailable = true
            )
            repository.saveDoctorProfile(newDoctor)
            activeDoctorId.value = customId
            showMessage("Licencia médica subida. Tu perfil está en revisión de aprobación.")
            
            // Auto approve after 3 seconds for friendly interactive sandbox feel!
            delay(3000)
            val approved = newDoctor.copy(isVerified = true)
            repository.saveDoctorProfile(approved)
            showMessage("¡Perfil de Doctor verificado y aprobado de forma automática!")
        }
    }

    fun updateDoctorAvailability(telemedicine: Boolean, home: Boolean, price: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            activeDoctorProfile.value?.let { current ->
                val updated = current.copy(
                    isTelemedicineAvailable = telemedicine,
                    isHomeAvailable = home,
                    price = price
                )
                repository.saveDoctorProfile(updated)
                showMessage("Ajustes de disponibilidad y tarifa actualizados")
            }
        }
    }

    // Driver registration
    fun registerDriver(name: String, license: String, vehiclePhoto: String, idCard: String, vehicleType: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val customId = "driver_" + name.lowercase().replace(" ", "_")
            val newDriver = DriverProfile(
                id = customId,
                name = name,
                licenseUrl = license,
                vehiclePhotoUrl = vehiclePhoto,
                idCardUrl = idCard,
                cleanRecord = true,
                isVerified = false,
                vehicleType = vehicleType
            )
            repository.saveDriverProfile(newDriver)
            activeDriverId.value = customId
            showMessage("Documentos de delivery cargados. Analizando antecedentes penales...")

            // Auto verify clean record after 3 seconds for sandbox demo
            delay(3000)
            val approved = newDriver.copy(isVerified = true)
            repository.saveDriverProfile(approved)
            showMessage("¡Antecedentes penales verificados limpios! Conductor Aprobado.")
        }
    }

    // Pharmacy request access via Email
    fun requestPharmacyAccess(name: String, email: String, address: String, phone: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val customId = "pharmacy_" + name.lowercase().replace(" ", "_")
            val newPharmacy = PharmacyProfile(
                id = customId,
                name = name,
                email = email,
                phone = phone,
                address = address,
                isVerified = false
            )
            repository.savePharmacyProfile(newPharmacy)
            activePharmacyId.value = customId
            showMessage("Negociación enviada a $email. Esperando aprobación...")

            delay(3000)
            val approved = newPharmacy.copy(isVerified = true)
            repository.savePharmacyProfile(approved)
            
            // Add some starting products for this pharmacy
            repository.saveProduct(ProductEntity(pharmacyId = customId, name = "Medicina Test A", price = 3.50, description = "Medicina de prueba", isRxRequired = false))
            repository.saveProduct(ProductEntity(pharmacyId = customId, name = "Medicina Test B (Receta)", price = 9.90, description = "Medicina de prueba controlada", isRxRequired = true))
            
            showMessage("¡Contrato firmado! El negocio '$name' ya está activo en MediExpress.")
        }
    }

    // Patient books appointment
    fun bookAppointment(familyMemberId: Int?, type: String, date: String, time: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val doctor = selectedDoctorForBooking.value ?: return@launch
            val appointment = Appointment(
                patientId = activePatientId.value,
                familyMemberId = familyMemberId,
                doctorId = doctor.id,
                type = type,
                date = date,
                time = time,
                price = doctor.price,
                status = "Pendiente"
            )
            repository.saveAppointment(appointment)
            
            // Immediately open chat for the newly created appointment
            delay(500)
            val latest = repository.getPatientAppointmentsFlow(activePatientId.value).firstOrNull()?.firstOrNull()
            if (latest != null) {
                activeChatAppointment.value = latest
            }
            showMessage("Cita con ${doctor.name} agendada para el $date a las $time. Esperando respuesta del médico.")
        }
    }

    // Send a message in real-time chat
    fun sendChatMessage(messageText: String) {
        val appt = activeChatAppointment.value ?: return
        if (messageText.isBlank()) return
        
        viewModelScope.launch(Dispatchers.IO) {
            val role = currentRole.value
            val senderId = if (role == "Patient") {
                patientProfile.value?.id ?: "patient_default"
            } else {
                activeDoctorProfile.value?.id ?: "doctor_espinoza"
            }
            val senderName = if (role == "Patient") {
                patientProfile.value?.name ?: "Paciente"
            } else {
                activeDoctorProfile.value?.name ?: "Dr(a). Especialista"
            }
            
            val msg = ChatMessage(
                appointmentId = appt.id,
                senderId = senderId,
                senderName = senderName,
                message = messageText
            )
            repository.saveChatMessage(msg)
        }
    }

    // Doctor simulation of GPS on the way to patient home
    fun startDoctorDeliverySimulation(appointmentId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val appt = repository.getAppointmentById(appointmentId) ?: return@launch
            trackingAppointmentId.value = appointmentId
            
            // Start points: Doctor office coordinates
            val startLat = -0.1750
            val startLng = -78.4750
            
            // End points: Patient address coordinates
            val endLat = -0.1807
            val endLng = -78.4678

            simulatedDoctorLatitude.value = startLat
            simulatedDoctorLongitude.value = startLng
            doctorSimulationProgress.value = 0f
            isDoctorSimulationRunning.value = true

            // Update appointment status to accepted but "isEnCamino = true"
            val updatedAppt = appt.copy(isEnCamino = true, doctorLat = startLat, doctorLng = startLng)
            repository.saveAppointment(updatedAppt)
            showMessage("¡Médico ha iniciado el viaje hacia tu domicilio! Sigue la ubicación por GPS en tiempo real.")

            val steps = 10
            for (i in 1..steps) {
                delay(1200)
                val progress = i.toFloat() / steps
                doctorSimulationProgress.value = progress
                val currentLat = startLat + (endLat - startLat) * progress
                val currentLng = startLng + (endLng - startLng) * progress
                simulatedDoctorLatitude.value = currentLat
                simulatedDoctorLongitude.value = currentLng
                
                val midAppt = repository.getAppointmentById(appointmentId) ?: break
                repository.saveAppointment(midAppt.copy(doctorLat = currentLat, doctorLng = currentLng))
            }

            isDoctorSimulationRunning.value = false
            showMessage("¡El médico ha llegado a tu domicilio!")
        }
    }

    // Doctor accepts/rejects appointment
    fun respondToAppointment(appointmentId: Int, accept: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val appointment = repository.getAppointmentById(appointmentId) ?: return@launch
            val newStatus = if (accept) "Aceptada" else "Rechazada"
            val updated = appointment.copy(status = newStatus)
            repository.saveAppointment(updated)
            showMessage("Cita #${appointmentId} " + if (accept) "Aceptada" else "Rechazada")
        }
    }

    // Doctor completes appointment, records clinical history and issues recipe
    fun completeAppointment(appointmentId: Int, diagnosis: String, symptoms: String, recipeNotes: String = "") {
        viewModelScope.launch(Dispatchers.IO) {
            val appointment = repository.getAppointmentById(appointmentId) ?: return@launch
            
            // Mark completed
            val updated = appointment.copy(status = "Completada")
            repository.saveAppointment(updated)

            // Save clinical record
            val record = MedicalRecord(
                patientId = appointment.patientId,
                familyMemberId = appointment.familyMemberId,
                doctorId = appointment.doctorId,
                doctorName = activeDoctorProfile.value?.name ?: "Médico Tratante",
                date = appointment.date,
                diagnosis = diagnosis,
                symptoms = symptoms,
                prescriptionNotes = recipeNotes,
                isPrescriptionVerified = recipeNotes.isNotEmpty()
            )
            repository.saveMedicalRecord(record)
            showMessage("Cita Médica Finalizada. Historial Clínico digital y receta digital registradas con éxito.")
        }
    }

    // Patient pays with registered credit card
    fun payAppointment(appointmentId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val appointment = repository.getAppointmentById(appointmentId) ?: return@launch
            val updated = appointment.copy(status = "Pagada")
            repository.saveAppointment(updated)
            showMessage("Pago de $${appointment.price} realizado con éxito con tu tarjeta registrada.")
        }
    }

    // Ratings
    fun rateDoctor(appointmentId: Int, rating: Float, comment: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val appointment = repository.getAppointmentById(appointmentId) ?: return@launch
            val updated = appointment.copy(doctorRating = rating, doctorComment = comment)
            repository.saveAppointment(updated)

            // Update doctor average rating
            repository.getDoctorProfileDirect(appointment.doctorId)?.let { doc ->
                val totalRating = doc.rating * doc.ratingCount + rating
                val newCount = doc.ratingCount + 1
                val newRating = totalRating / newCount
                repository.saveDoctorProfile(doc.copy(rating = newRating, ratingCount = newCount))
            }
            showMessage("¡Gracias por calificar al médico!")
        }
    }

    fun ratePatient(appointmentId: Int, rating: Float, comment: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val appointment = repository.getAppointmentById(appointmentId) ?: return@launch
            val updated = appointment.copy(patientRating = rating, patientComment = comment)
            repository.saveAppointment(updated)
            showMessage("¡Calificación del paciente guardada!")
        }
    }

    // Cart Management
    fun addToCart(product: ProductEntity) {
        val current = cart.value.toMutableMap()
        current[product.id] = (current[product.id] ?: 0) + 1
        cart.value = current
        showMessage("${product.name} añadido al carrito")
    }

    fun addToCartWithQuantity(product: ProductEntity, quantity: Int) {
        val current = cart.value.toMutableMap()
        current[product.id] = quantity
        cart.value = current
        showMessage("${product.name} (x$quantity) en el carrito")
    }

    fun removeFromCart(product: ProductEntity) {
        val current = cart.value.toMutableMap()
        val currentQty = current[product.id] ?: 0
        if (currentQty <= 1) {
            current.remove(product.id)
        } else {
            current[product.id] = currentQty - 1
        }
        cart.value = current
    }

    fun clearCart() {
        cart.value = emptyMap()
    }

    // Patient Checkout Order for Medicines
    fun checkoutDelivery(pharmacyId: String, total: Double, hasRxRequired: Boolean, prescriptionPhoto: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            // Simple items JSON serialisation (id-qty)
            val itemsString = cart.value.map { "${it.key}:${it.value}" }.joinToString(",")

            val order = DeliveryOrder(
                patientId = activePatientId.value,
                pharmacyId = pharmacyId,
                driverId = activeDriverId.value, // default driver
                status = "En_Camino", // start en camino immediately because it is paid
                prescriptionPhotoUrl = prescriptionPhoto,
                prescriptionStatus = if (hasRxRequired) "Aprobada" else "Ninguna",
                itemsJson = itemsString,
                totalPrice = total
            )
            val orderId = repository.saveDeliveryOrder(order)
            clearCart()
            uploadedPrescriptionUri.value = null
            showMessage("¡Pago de delivery procesado con éxito! El motorizado está en camino.")

            // Auto switch navigation state so the user sees live map
            patientActiveTab.value = "historial"
            patientHistorialSubTab.value = "pedidos"

            // Start delivery simulation right away
            startDeliverySimulation(orderId.toInt())
        }
    }

    // Patient uploads prescription later
    fun uploadPrescriptionForOrder(orderId: Int, photoUrl: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = repository.getDeliveryOrderById(orderId) ?: return@launch
            val updated = order.copy(
                prescriptionPhotoUrl = photoUrl,
                status = "Pendiente_Aprobacion_Receta",
                prescriptionStatus = "Pendiente"
            )
            repository.saveDeliveryOrder(updated)
            showMessage("Receta médica cargada. La farmacia verificará la autenticidad.")
        }
    }

    // Pharmacy approves/rejects Prescription
    fun respondToPrescription(orderId: Int, approve: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = repository.getDeliveryOrderById(orderId) ?: return@launch
            val newStatus = if (approve) "Despachando" else "Rechazado"
            val newRxStatus = if (approve) "Aprobada" else "Rechazada"
            val updated = order.copy(status = newStatus, prescriptionStatus = newRxStatus)
            repository.saveDeliveryOrder(updated)
            showMessage(if (approve) "Receta aprobada. Preparando medicamentos para despacho." else "Receta rechazada: Foto ilegible o receta inválida.")
        }
    }

    // Pharmacy dispatches order to driver
    fun dispatchOrder(orderId: Int, driverId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = repository.getDeliveryOrderById(orderId) ?: return@launch
            val updated = order.copy(driverId = driverId, status = "En_Camino")
            repository.saveDeliveryOrder(updated)
            showMessage("Pedido despachado con el repartidor.")
        }
    }

    // Driver updates order status (Simulating movement & delivery)
    fun startDeliverySimulation(orderId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = repository.getDeliveryOrderById(orderId) ?: return@launch
            trackingOrderId.value = orderId
            
            // Start points: Fybeca Foch coordinates
            val startLat = -0.1825
            val startLng = -78.4908
            // End points: Patient address coordinates
            val endLat = -0.1807
            val endLng = -78.4678

            simulatedDriverLatitude.value = startLat
            simulatedDriverLongitude.value = startLng
            simulationProgress.value = 0f
            isSimulationRunning.value = true

            // Update order to En_Camino
            repository.saveDeliveryOrder(order.copy(status = "En_Camino", driverId = activeDriverId.value))

            // Simulate step-by-step coordinates (Quito trajectory)
            val steps = 10
            for (i in 1..steps) {
                delay(1200)
                val progress = i.toFloat() / steps
                simulationProgress.value = progress
                simulatedDriverLatitude.value = startLat + (endLat - startLat) * progress
                simulatedDriverLongitude.value = startLng + (endLng - startLng) * progress
            }

            // Completed delivery
            val completedOrder = order.copy(
                status = "Entregado",
                driverId = activeDriverId.value,
                currentLat = endLat,
                currentLng = endLng
            )
            repository.saveDeliveryOrder(completedOrder)
            isSimulationRunning.value = false
            showMessage("¡Repartidor ha llegado a tu ubicación y entregó los medicamentos!")
        }
    }

    // Driver completes manually if not simulating
    fun completeDeliveryManually(orderId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = repository.getDeliveryOrderById(orderId) ?: return@launch
            val updated = order.copy(status = "Entregado")
            repository.saveDeliveryOrder(updated)
            showMessage("Pedido marcado como Entregado.")
        }
    }

    // Driver & Patient ratings
    fun rateDriver(orderId: Int, rating: Float, comment: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = repository.getDeliveryOrderById(orderId) ?: return@launch
            val updated = order.copy(driverRating = rating, driverComment = comment)
            repository.saveDeliveryOrder(updated)

            // Update driver average rating
            order.driverId?.let { drId ->
                repository.getDriverProfileDirect(drId)?.let { dr ->
                    val totalRating = dr.rating * dr.ratingCount + rating
                    val newCount = dr.ratingCount + 1
                    val newRating = totalRating / newCount
                    repository.saveDriverProfile(dr.copy(rating = newRating, ratingCount = newCount))
                }
            }
            showMessage("¡Gracias por calificar la entrega del repartidor!")
        }
    }

    fun ratePatientForDelivery(orderId: Int, rating: Float, comment: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = repository.getDeliveryOrderById(orderId) ?: return@launch
            val updated = order.copy(patientRating = rating, patientComment = comment)
            repository.saveDeliveryOrder(updated)
            showMessage("Calificación del paciente guardada.")
        }
    }

    // Security Panic Buttons
    fun triggerPoliceAlert(role: String, location: String) {
        alertSenderRole.value = role
        alertLocation.value = location
        isPoliceAlertActive.value = true
        showMessage("🚨 ALERTA DE SEGURIDAD ENVIADA A LA POLICÍA NACIONAL EN QUITO")
    }

    fun triggerAmbulanceAlert(role: String, location: String) {
        alertSenderRole.value = role
        alertLocation.value = location
        isAmbulanceAlertActive.value = true
        showMessage("🚑 ALERTA DE EMERGENCIA MÉDICA ENVIADA AL 911")
    }

    fun dismissPoliceAlert() {
        isPoliceAlertActive.value = false
    }

    fun dismissAmbulanceAlert() {
        isAmbulanceAlertActive.value = false
    }

    fun saveProduct(product: ProductEntity) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.saveProduct(product)
            showMessage("Inventario de medicamento '${product.name}' actualizado")
        }
    }
}
