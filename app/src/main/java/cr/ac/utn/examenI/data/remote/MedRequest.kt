package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.MedEntity
import cr.ac.utn.examenI.data.local.entities.toMedicationList

data class MedRequest(
    val id: String,
    val name: String,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String,
    val address: String,
    val medications: List<String>,
    val bloodPressure: String,
    val weight: Double,
    val height: Double,
    val oxygen: Double,
    val dateTime: String,
    val createdBy: String
)

fun MedEntity.toRequest(createdBy: String) = MedRequest(
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone,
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