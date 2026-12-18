package cr.ac.utn.examenI.domain.model

data class MedModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    val phoneNumber: String = "",
    override val email: String = "",
    override val address: String = "",
    val medications: List<String> = emptyList(),
    val bloodPressure: String = "",
    val weight: Double = 0.0,
    val height: Double = 0.0,
    val oxygen: Double = 0.0,
    val dateTime: String = "",
    val createdBy: String = ""
) : Person(
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    email = email,
    address = address
)