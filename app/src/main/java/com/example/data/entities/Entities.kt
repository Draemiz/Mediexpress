package com.example.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "patient_profiles")
data class PatientProfile(
    @PrimaryKey val id: String = "patient_default",
    val name: String,
    val phone: String,
    val email: String,
    val cedula: String,
    val address: String,
    val latitude: Double = -0.1807, // Quito center defaults
    val longitude: Double = -78.4678,
    val creditCardNum: String = ""
)

@Entity(tableName = "family_members")
data class FamilyMember(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientId: String,
    val name: String,
    val category: String, // "Hijo", "Adulto Mayor", "Discapacidad", "Mascota"
    val age: Int,
    val details: String = ""
)

@Entity(tableName = "doctor_profiles")
data class DoctorProfile(
    @PrimaryKey val id: String,
    val name: String,
    val specialty: String,
    val price: Double,
    val licenseUrl: String = "",
    val isVerified: Boolean = false,
    val isTelemedicineAvailable: Boolean = true,
    val isHomeAvailable: Boolean = true,
    val latitude: Double = -0.1750,
    val longitude: Double = -78.4750,
    val rating: Float = 4.8f,
    val ratingCount: Int = 12
)

@Entity(tableName = "driver_profiles")
data class DriverProfile(
    @PrimaryKey val id: String,
    val name: String,
    val licenseUrl: String = "",
    val vehiclePhotoUrl: String = "",
    val idCardUrl: String = "",
    val cleanRecord: Boolean = false,
    val isVerified: Boolean = false,
    val currentLatitude: Double = -0.1900,
    val currentLongitude: Double = -78.4800,
    val vehicleType: String = "Moto", // "Moto" or "Auto"
    val rating: Float = 4.9f,
    val ratingCount: Int = 8
)

@Entity(tableName = "pharmacy_profiles")
data class PharmacyProfile(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val address: String,
    val latitude: Double = -0.1650,
    val longitude: Double = -78.4550,
    val isVerified: Boolean = false
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val pharmacyId: String,
    val name: String,
    val price: Double,
    val description: String,
    val isRxRequired: Boolean,
    val promotion: String? = null, // e.g. "15% OFF"
    val imageUrl: String = ""
)

@Entity(tableName = "appointments")
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientId: String,
    val familyMemberId: Int? = null, // null means the patient themselves
    val doctorId: String,
    val type: String, // "Telemedicina" or "Domicilio"
    val date: String,
    val time: String,
    val price: Double,
    val status: String, // "Pendiente", "Aceptada", "Rechazada", "Completada", "Pagada"
    val doctorRating: Float = 0f,
    val doctorComment: String = "",
    val patientRating: Float = 0f,
    val patientComment: String = "",
    val isEnCamino: Boolean = false,
    val doctorLat: Double = -0.1750,
    val doctorLng: Double = -78.4750
)

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val appointmentId: Int,
    val senderId: String,
    val senderName: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "delivery_orders")
data class DeliveryOrder(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientId: String,
    val pharmacyId: String,
    val driverId: String? = null,
    val status: String, // "Pendiente_Receta", "Pendiente_Aprobacion_Receta", "Despachando", "En_Camino", "Entregado", "Rechazado"
    val prescriptionPhotoUrl: String? = null,
    val prescriptionStatus: String = "Ninguna", // "Ninguna", "Pendiente", "Aprobada", "Rechazada"
    val itemsJson: String, // List of product IDs + quantities
    val totalPrice: Double,
    val driverRating: Float = 0f,
    val driverComment: String = "",
    val patientRating: Float = 0f,
    val patientComment: String = "",
    val currentLat: Double = -0.1650,
    val currentLng: Double = -78.4550
)

@Entity(tableName = "medical_records")
data class MedicalRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientId: String,
    val familyMemberId: Int? = null,
    val doctorId: String,
    val doctorName: String,
    val date: String,
    val diagnosis: String,
    val symptoms: String,
    val prescriptionNotes: String = "",
    val isPrescriptionVerified: Boolean = false
)
