package cr.ac.utn.examenI.domain.model

data class VacModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val vaccineName: String = "",
    val appliedDoses: Int = 0,
    val totalDoses: Int = 0,
    val nextDoseDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = listOf(name, firstName, lastName)
            .filter { it.isNotBlank() }
            .joinToString(" ") + " - $vaccineName ($appliedDoses/$totalDoses)"
}