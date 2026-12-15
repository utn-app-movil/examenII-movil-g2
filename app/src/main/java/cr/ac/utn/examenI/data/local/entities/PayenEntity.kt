package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.PayenModel

@Entity(tableName = "tbl_policy_payments")
data class PayenEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val policyNumber: String = "",
    val premium: Double = 0.0,
    val insurer: String = "",
    val coverage: Double = 0.0,
    val createdBy: String = ""
) {
    fun toDomain() = PayenModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone?.toIntOrNull() ?: 0,
        email = email ?: "",
        address = address ?: "",
        policyNumber = policyNumber ?: "",
        premium = premium ?: 0.0,
        insurer = insurer ?: "",
        coverage = coverage ?: 0.0,
        createdBy = createdBy ?: ""
    )
}

fun PayenModel.toEntity() = PayenEntity(
    recordId = recordId,
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone.toString(),
    email = email ?: "",
    address = address ?: "",
    policyNumber = policyNumber ?: "",
    premium = premium,
    insurer = insurer ?: "",
    coverage = coverage,
    createdBy = createdBy ?: ""
)