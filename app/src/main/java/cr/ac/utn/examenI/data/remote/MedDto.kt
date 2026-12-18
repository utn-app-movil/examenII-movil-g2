package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.MED_SEPARATOR
import cr.ac.utn.examenI.data.local.entities.MedEntity

data class MedDto(
    val recordId: String? = null,
    val id: String? = null,
    val name: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val medications: List<String>? = null,
    val bloodPressure: String? = null,
    val weight: Double? = null,
    val height: Double? = null,
    val oxygen: Double? = null,
    val dateTime: String? = null,
    val createdBy: String? = null
)

fun MedDto.toEntity() = MedEntity(
    recordId = recordId.orEmpty(),
    id = id.orEmpty(),
    name = name.orEmpty(),
    firstName = firstName.orEmpty(),
    lastName = lastName.orEmpty(),
    phone = phone.orEmpty(),
    email = email.orEmpty(),
    address = address.orEmpty(),
    medications = medications.orEmpty().joinToString(MED_SEPARATOR),
    bloodPressure = bloodPressure.orEmpty(),
    weight = weight ?: 0.0,
    height = height ?: 0.0,
    oxygen = oxygen ?: 0.0,
    dateTime = dateTime.orEmpty(),
    createdBy = createdBy.orEmpty()
)