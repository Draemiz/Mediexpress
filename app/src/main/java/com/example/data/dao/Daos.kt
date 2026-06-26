package com.example.data.dao

import androidx.room.*
import com.example.data.entities.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MediExpressDao {

    // Patient
    @Query("SELECT * FROM patient_profiles WHERE id = :id LIMIT 1")
    fun getPatientProfileFlow(id: String): Flow<PatientProfile?>

    @Query("SELECT * FROM patient_profiles WHERE id = :id LIMIT 1")
    suspend fun getPatientProfileDirect(id: String): PatientProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPatientProfile(profile: PatientProfile)

    // Family Members
    @Query("SELECT * FROM family_members WHERE patientId = :patientId")
    fun getFamilyMembersFlow(patientId: String): Flow<List<FamilyMember>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamilyMember(member: FamilyMember)

    @Query("DELETE FROM family_members WHERE id = :id")
    suspend fun deleteFamilyMember(id: Int)

    // Doctor
    @Query("SELECT * FROM doctor_profiles")
    fun getAllDoctorsFlow(): Flow<List<DoctorProfile>>

    @Query("SELECT * FROM doctor_profiles WHERE id = :id LIMIT 1")
    fun getDoctorProfileFlow(id: String): Flow<DoctorProfile?>

    @Query("SELECT * FROM doctor_profiles WHERE id = :id LIMIT 1")
    suspend fun getDoctorProfileDirect(id: String): DoctorProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDoctorProfile(profile: DoctorProfile)

    // Driver
    @Query("SELECT * FROM driver_profiles")
    fun getAllDriversFlow(): Flow<List<DriverProfile>>

    @Query("SELECT * FROM driver_profiles WHERE id = :id LIMIT 1")
    fun getDriverProfileFlow(id: String): Flow<DriverProfile?>

    @Query("SELECT * FROM driver_profiles WHERE id = :id LIMIT 1")
    suspend fun getDriverProfileDirect(id: String): DriverProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriverProfile(profile: DriverProfile)

    // Pharmacy
    @Query("SELECT * FROM pharmacy_profiles")
    fun getAllPharmaciesFlow(): Flow<List<PharmacyProfile>>

    @Query("SELECT * FROM pharmacy_profiles WHERE id = :id LIMIT 1")
    suspend fun getPharmacyProfileDirect(id: String): PharmacyProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPharmacyProfile(profile: PharmacyProfile)

    // Products
    @Query("SELECT * FROM products WHERE pharmacyId = :pharmacyId")
    fun getProductsFlow(pharmacyId: String): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products")
    fun getAllProductsFlow(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    // Appointment
    @Query("SELECT * FROM appointments ORDER BY id DESC")
    fun getAllAppointmentsFlow(): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE patientId = :patientId ORDER BY id DESC")
    fun getPatientAppointmentsFlow(patientId: String): Flow<List<Appointment>>

    @Query("SELECT * FROM appointments WHERE doctorId = :doctorId ORDER BY id DESC")
    fun getDoctorAppointmentsFlow(doctorId: String): Flow<List<Appointment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAppointment(appointment: Appointment)

    @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
    suspend fun getAppointmentById(id: Int): Appointment?

    // Delivery Order
    @Query("SELECT * FROM delivery_orders ORDER BY id DESC")
    fun getAllDeliveryOrdersFlow(): Flow<List<DeliveryOrder>>

    @Query("SELECT * FROM delivery_orders WHERE patientId = :patientId ORDER BY id DESC")
    fun getPatientDeliveryOrdersFlow(patientId: String): Flow<List<DeliveryOrder>>

    @Query("SELECT * FROM delivery_orders WHERE pharmacyId = :pharmacyId ORDER BY id DESC")
    fun getPharmacyDeliveryOrdersFlow(pharmacyId: String): Flow<List<DeliveryOrder>>

    @Query("SELECT * FROM delivery_orders WHERE driverId = :driverId ORDER BY id DESC")
    fun getDriverDeliveryOrdersFlow(driverId: String): Flow<List<DeliveryOrder>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDeliveryOrder(order: DeliveryOrder): Long

    @Query("SELECT * FROM delivery_orders WHERE id = :id LIMIT 1")
    suspend fun getDeliveryOrderById(id: Int): DeliveryOrder?

    // Medical Records
    @Query("SELECT * FROM medical_records WHERE patientId = :patientId ORDER BY id DESC")
    fun getPatientMedicalRecordsFlow(patientId: String): Flow<List<MedicalRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicalRecord(record: MedicalRecord)

    // Chat Messages
    @Query("SELECT * FROM chat_messages WHERE appointmentId = :appointmentId ORDER BY timestamp ASC")
    fun getChatMessagesFlow(appointmentId: Int): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)
}
