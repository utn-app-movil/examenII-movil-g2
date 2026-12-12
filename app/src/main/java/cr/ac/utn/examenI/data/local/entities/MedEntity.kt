package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.MedModel

const val MED_SEPARATOR = "\n"

@Entity(tableName = "tbl_medications")
data class MedEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val medications: String = "",
    val bloodPressure: String = "",
    val weight: Double = 0.0,
    val height: Double = 0.0,
    val oxygen: Double = 0.0,
    val dateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = MedModel(
        recordId = recordId,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phoneNumber = phone,
        email = email,
        address = address,
        medications = medications.toMedicationList(),
        bloodPressure = bloodPressure,
        weight = weight,
        height = height,
        oxygen = oxygen,
        dateTime = dateTime,
        createdBy = createdBy
    )
}

fun String.toMedicationList(): List<String> =
    split(MED_SEPARATOR).filter { it.isNotBlank() }

fun MedModel.toEntity() = MedEntity(
    recordId = recordId,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phoneNumber,
    email = email,
    address = address,
    medications = medications.joinToString(MED_SEPARATOR),
    bloodPressure = bloodPressure,
    weight = weight,
    height = height,
    oxygen = oxygen,
    dateTime = dateTime,
    createdBy = createdBy
)