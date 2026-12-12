package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.VacModel


@Entity(tableName = "tbl_vaccines")
data class VacEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val patientName: String = "",
    val firstName: String = "",
    val lastName: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val vaccineName: String = "",
    val appliedDoses: Int = 0,
    val totalDoses: Int = 0,
    val nextDoseDate: String? = null,
    val createdBy: String? = null,
    val createdAt: String? = null,
    val updatedBy: String? = null,
    val updatedAt: String? = null
) {
    fun toDomain() = VacModel(
        recordId = recordId,
        id = id,
        name = patientName,
        firstName = firstName,
        lastName = lastName.orEmpty(),
        phone = phone.orEmpty().toIntOrNull() ?: 0,
        email = email.orEmpty(),
        address = address.orEmpty(),
        vaccineName = vaccineName,
        appliedDoses = appliedDoses,
        totalDoses = totalDoses,
        nextDoseDate = nextDoseDate.orEmpty(),
        createdBy = createdBy.orEmpty()
    )
}

fun VacModel.toEntity() = VacEntity(
    recordId = recordId,
    id = id,
    patientName = name,
    firstName = firstName,
    lastName = lastName,
    phone = if (phone > 0) phone.toString() else "",
    email = email,
    address = address,
    vaccineName = vaccineName,
    appliedDoses = appliedDoses,
    totalDoses = totalDoses,
    nextDoseDate = nextDoseDate.ifBlank { null },
    createdBy = createdBy
)