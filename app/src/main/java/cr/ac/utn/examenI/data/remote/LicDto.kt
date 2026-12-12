package cr.ac.utn.examenI.data.remote

import cr.ac.utn.examenI.data.local.entities.LicEntity

data class LicDto(
    val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val licenseTypes: List<String> = emptyList(),
    val medicalCode: String = "",
    val score: Int = 0,
    val dateTime: String = "",
    val createdBy: String = ""
) {
    fun toEntity() = LicEntity(
        recordId = recordId,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone.toIntOrNull() ?: 0,
        email = email,
        address = address,
        licenseTypes = licenseTypes.joinToString(","),
        medicalCode = medicalCode,
        points = score,
        issueDate = dateTime,
        createdBy = createdBy
    )
}

fun LicEntity.toDto() = LicDto(
    recordId = recordId,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone.toString(),
    email = email,
    address = address,
    licenseTypes = licenseTypes.split(",")
        .map { it.trim() }
        .filter { it.isNotEmpty() },
    medicalCode = medicalCode,
    score = points,
    dateTime = issueDate,
    createdBy = createdBy
)