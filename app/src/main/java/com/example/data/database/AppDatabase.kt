package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.dao.MediExpressDao
import com.example.data.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        PatientProfile::class,
        FamilyMember::class,
        DoctorProfile::class,
        DriverProfile::class,
        PharmacyProfile::class,
        ProductEntity::class,
        Appointment::class,
        DeliveryOrder::class,
        MedicalRecord::class,
        ChatMessage::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun mediExpressDao(): MediExpressDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mediexpress_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDatabase(database.mediExpressDao())
                }
            }
        }

        suspend fun populateDatabase(dao: MediExpressDao) {
            // 1. Seed Default Patient
            dao.insertPatientProfile(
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

            // 2. Seed Family Members
            dao.insertFamilyMember(
                FamilyMember(
                    patientId = "patient_default",
                    name = "Sofi Andrade",
                    category = "Hijo",
                    age = 8,
                    details = "Alergia a la penicilina, asma leve"
                )
            )
            dao.insertFamilyMember(
                FamilyMember(
                    patientId = "patient_default",
                    name = "Abuela María",
                    category = "Adulto Mayor",
                    age = 78,
                    details = "Hipertensión arterial, movilidad reducida"
                )
            )
            dao.insertFamilyMember(
                FamilyMember(
                    patientId = "patient_default",
                    name = "Ranger",
                    category = "Mascota",
                    age = 3,
                    details = "Golden Retriever. Al día con vacunas"
                )
            )

            // 3. Seed Doctors
            dao.insertDoctorProfile(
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
            dao.insertDoctorProfile(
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
            dao.insertDoctorProfile(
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
            dao.insertDoctorProfile(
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

            // 4. Seed Drivers (Riders)
            dao.insertDriverProfile(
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
            dao.insertDriverProfile(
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

            // 5. Seed Pharmacies
            dao.insertPharmacyProfile(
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
            dao.insertPharmacyProfile(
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
            dao.insertPharmacyProfile(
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

            // 6. Seed Products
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
                dao.insertProduct(p)
            }
        }
    }
}
