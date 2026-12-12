package cr.ac.utn.examenI.domain.model

data class PayModel(
    val recordId: String = "",
    override val id: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val position: String = "",
    val grossSalary: Double = 0.0,
    val extraHours: Double = 0.0,
    val deductions: Double = 0.0,
    val netSalary: Double = 0.0,
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$name $firstName $lastName - Puesto: $position - Neto: \$$netSalary".trim()
}
