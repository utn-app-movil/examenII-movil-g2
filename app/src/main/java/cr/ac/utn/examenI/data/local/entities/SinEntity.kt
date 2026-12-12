package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.SinModel

@Entity(tableName = "tbl_sinpe")
data class SinEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val originPhone: String = "",
    val email: String = "",
    val address: String = "",
    val recipientPhone: String = "",
    val recipientName: String = "",
    val amount: Double = 0.0,
    val description: String = "",
    val dateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = SinModel(
        recordId = recordId.orEmpty(),
        id = id.orEmpty(),
        name = name.orEmpty(),
        firstName = firstName.orEmpty(),
        lastName = lastName.orEmpty(),
        phone = originPhone.orEmpty().toIntOrNull() ?: 0,
        email = email.orEmpty(),
        address = address.orEmpty(),
        recipientPhone = recipientPhone.orEmpty().toIntOrNull() ?: 0,
        recipientName = recipientName.orEmpty(),
        amount = amount,
        description = description.orEmpty(),
        dateTime = dateTime.orEmpty(),
        createdBy = createdBy.orEmpty()
    )
}

fun SinModel.toEntity() = SinEntity(
    recordId = recordId,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    originPhone = if (phone > 0) phone.toString() else "",
    email = email,
    address = address,
    recipientPhone = if (recipientPhone > 0) recipientPhone.toString() else "",
    recipientName = recipientName,
    amount = amount,
    description = description,
    dateTime = dateTime,
    createdBy = createdBy
)
