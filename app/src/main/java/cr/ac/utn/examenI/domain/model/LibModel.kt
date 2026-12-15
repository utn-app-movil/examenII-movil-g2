package cr.ac.utn.examenI.domain.model

data class LibModel(
    val recordId: String = "",
    override val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val reservedBooks: List<String> = emptyList(),
    val branch: String = "",
    val resDate: String = "",
    val retDate: String = "",
    val createdBy: String = ""
) : Identifier(id) {
    override val fullName: String
        get() = "$name $firstName $lastName - Libros: ${reservedBooks.joinToString(", ")} ($branch)".trim()
}
