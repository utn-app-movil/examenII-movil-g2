package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.PhaEntity

data class PhaDto(
    val recordId: String? = null,
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val medicationTypes: List<String> = emptyList(),
    val totalAmount: Double = 0.0,
    val dateTime: String = "",
    val createdBy: String = ""
)

fun PhaEntity.toDto() = PhaDto(
    recordId = recordId.ifBlank { null },
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toString(),
    email = email,
    address = address,
    medicationTypes = medicineName.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() },
    totalAmount = totalPrice,
    dateTime = saleDateTime,
    createdBy = createdBy
)

fun PhaDto.toEntity() = PhaEntity(
    recordId = recordId.orEmpty(),
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toIntOrNull() ?: 0,
    email = email,
    address = address,
    medicineName = medicationTypes.joinToString(", "),
    totalPrice = totalAmount,
    saleDateTime = dateTime,
    createdBy = createdBy
)