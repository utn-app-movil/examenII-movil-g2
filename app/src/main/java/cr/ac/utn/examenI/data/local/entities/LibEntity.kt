package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.LibModel

@Entity(tableName = "tbl_books")
data class LibEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val reservedBooks: String = "",
    val branch: String = "",
    val resDate: String = "",
    val retDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = LibModel(
        recordId = recordId.ifEmpty { id },
        id = id.ifEmpty { recordId },
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone,
        email = email,
        address = address,
        reservedBooks = if (reservedBooks.isBlank()) emptyList() else reservedBooks.split(",").map { it.trim() },
        branch = branch,
        resDate = resDate,
        retDate = retDate,
        createdBy = createdBy
    )
}

fun LibModel.toEntity() = LibEntity(
    recordId = recordId.ifEmpty { id },
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone,
    email = email,
    address = address,
    reservedBooks = reservedBooks.joinToString(", "),
    branch = branch,
    resDate = resDate,
    retDate = retDate,
    createdBy = createdBy
)
