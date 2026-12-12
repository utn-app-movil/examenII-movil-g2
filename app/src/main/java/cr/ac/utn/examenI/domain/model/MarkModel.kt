package cr.ac.utn.examenI.domain.model

data class MarkModel(
    override val id: String = "",
    val recordId: String = "",
    override val name: String = "",
    override val firstName: String = "",
    override val lastName: String = "",
    override val phone: Int = 0,
    override val email: String = "",
    override val address: String = "",
    val campaignName: String = "",
    val channel: String = "",
    val budget: Double = 0.0,
    val actualExpense: Double = 0.0,
    val active: Boolean = true,
    val startDate: String = "",
    val endDate: String = "",
    val createdBy: String = ""
) : Person(id, name, firstName, lastName, phone, email, address) {
    override val fullName: String
        get() = "$campaignName ($channel)"
}