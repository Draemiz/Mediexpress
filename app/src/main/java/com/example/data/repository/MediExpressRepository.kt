package com.example.data.repository

import com.example.data.dao.MediExpressDao
import com.example.data.entities.*
import kotlinx.coroutines.flow.Flow

class MediExpressRepository(private val dao: MediExpressDao) {

    // Patient Profile
    fun getPatientProfileFlow(id: String): Flow<PatientProfile?> = dao.getPatientProfileFlow(id)
    suspend fun getPatientProfileDirect(id: String): PatientProfile? = dao.getPatientProfileDirect(id)
    suspend fun savePatientProfile(profile: PatientProfile) = dao.insertPatientProfile(profile)

    // Family members
    fun getFamilyMembersFlow(patientId: String): Flow<List<FamilyMember>> = dao.getFamilyMembersFlow(patientId)
    suspend fun saveFamilyMember(member: FamilyMember) = dao.insertFamilyMember(member)
    suspend fun deleteFamilyMember(id: Int) = dao.deleteFamilyMember(id)

    // Doctors
    fun getAllDoctorsFlow(): Flow<List<DoctorProfile>> = dao.getAllDoctorsFlow()
    fun getDoctorProfileFlow(id: String): Flow<DoctorProfile?> = dao.getDoctorProfileFlow(id)
    suspend fun getDoctorProfileDirect(id: String): DoctorProfile? = dao.getDoctorProfileDirect(id)
    suspend fun saveDoctorProfile(profile: DoctorProfile) = dao.insertDoctorProfile(profile)

    // Drivers
    fun getAllDriversFlow(): Flow<List<DriverProfile>> = dao.getAllDriversFlow()
    fun getDriverProfileFlow(id: String): Flow<DriverProfile?> = dao.getDriverProfileFlow(id)
    suspend fun getDriverProfileDirect(id: String): DriverProfile? = dao.getDriverProfileDirect(id)
    suspend fun saveDriverProfile(profile: DriverProfile) = dao.insertDriverProfile(profile)

    // Pharmacies
    fun getAllPharmaciesFlow(): Flow<List<PharmacyProfile>> = dao.getAllPharmaciesFlow()
    suspend fun getPharmacyProfileDirect(id: String): PharmacyProfile? = dao.getPharmacyProfileDirect(id)
    suspend fun savePharmacyProfile(profile: PharmacyProfile) = dao.insertPharmacyProfile(profile)

    // Products
    fun getProductsFlow(pharmacyId: String): Flow<List<ProductEntity>> = dao.getProductsFlow(pharmacyId)
    fun getAllProductsFlow(): Flow<List<ProductEntity>> = dao.getAllProductsFlow()
    suspend fun saveProduct(product: ProductEntity) = dao.insertProduct(product)

    // Appointments
    fun getAllAppointmentsFlow(): Flow<List<Appointment>> = dao.getAllAppointmentsFlow()
    fun getPatientAppointmentsFlow(patientId: String): Flow<List<Appointment>> = dao.getPatientAppointmentsFlow(patientId)
    fun getDoctorAppointmentsFlow(doctorId: String): Flow<List<Appointment>> = dao.getDoctorAppointmentsFlow(doctorId)
    suspend fun saveAppointment(appointment: Appointment) = dao.insertAppointment(appointment)
    suspend fun getAppointmentById(id: Int): Appointment? = dao.getAppointmentById(id)

    // Delivery Orders
    fun getAllDeliveryOrdersFlow(): Flow<List<DeliveryOrder>> = dao.getAllDeliveryOrdersFlow()
    fun getPatientDeliveryOrdersFlow(patientId: String): Flow<List<DeliveryOrder>> = dao.getPatientDeliveryOrdersFlow(patientId)
    fun getPharmacyDeliveryOrdersFlow(pharmacyId: String): Flow<List<DeliveryOrder>> = dao.getPharmacyDeliveryOrdersFlow(pharmacyId)
    fun getDriverDeliveryOrdersFlow(driverId: String): Flow<List<DeliveryOrder>> = dao.getDriverDeliveryOrdersFlow(driverId)
    suspend fun saveDeliveryOrder(order: DeliveryOrder): Long = dao.insertDeliveryOrder(order)
    suspend fun getDeliveryOrderById(id: Int): DeliveryOrder? = dao.getDeliveryOrderById(id)

    // Medical Records
    fun getPatientMedicalRecordsFlow(patientId: String): Flow<List<MedicalRecord>> = dao.getPatientMedicalRecordsFlow(patientId)
    suspend fun saveMedicalRecord(record: MedicalRecord) = dao.insertMedicalRecord(record)

    // Chat Messages
    fun getChatMessagesFlow(appointmentId: Int): Flow<List<ChatMessage>> = dao.getChatMessagesFlow(appointmentId)
    suspend fun saveChatMessage(message: ChatMessage) = dao.insertChatMessage(message)
}
