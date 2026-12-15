package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.MarkModel

@Entity(tableName = "tbl_marketing")
data class MarkEntity(
    @PrimaryKey val recordId: String = "",
    val id: String? = null,
    val name: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val address: String? = null,
    val campaignName: String? = null,
    val channel: String? = null,
    val budget: Double? = null,
    val actualExpense: Double? = null,
    val active: Boolean? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val createdBy: String? = null
) {
    fun toDomain() = MarkModel(
        recordId = recordId,
        id = id.orEmpty(),
        name = name.orEmpty(),
        firstName = firstName.orEmpty(),
        lastName = lastName.orEmpty(),
        phone = phone?.toIntOrNull() ?: 0,
        email = email.orEmpty(),
        address = address.orEmpty(),
        campaignName = campaignName.orEmpty(),
        channel = channel.orEmpty(),
        budget = budget ?: 0.0,
        actualExpense = actualExpense ?: 0.0,
        active = active ?: false,
        startDate = startDate.orEmpty(),
        endDate = endDate.orEmpty(),
        createdBy = createdBy.orEmpty()
    )
}

fun MarkModel.toEntity() = MarkEntity(
    recordId = if (recordId.isNotBlank()) recordId else id,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = if (phone > 0) phone.toString() else "",
    email = email,
    address = address,
    campaignName = campaignName,
    channel = channel,
    budget = budget,
    actualExpense = actualExpense,
    active = active,
    startDate = startDate,
    endDate = endDate,
    createdBy = createdBy
)