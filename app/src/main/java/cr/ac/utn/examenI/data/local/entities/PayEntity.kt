package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.PayModel

@Entity(tableName = "tbl_payroll")
data class PayEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val position: String = "",
    val grossSalary: Double = 0.0,
    val extraHours: Double = 0.0,
    val deductions: Double = 0.0,
    val netSalary: Double = 0.0,
    val createdBy: String = ""
) {
    fun toDomain() = PayModel(
        recordId = if (recordId.isNotEmpty()) recordId else id,
        id = if (id.isNotEmpty()) id else recordId,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone,
        email = email,
        address = address,
        position = position,
        grossSalary = grossSalary,
        extraHours = extraHours,
        deductions = deductions,
        netSalary = netSalary,
        createdBy = createdBy
    )
}

fun PayModel.toEntity() = PayEntity(
    recordId = if (recordId.isNotEmpty()) recordId else id,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone,
    email = email,
    address = address,
    position = position,
    grossSalary = grossSalary,
    extraHours = extraHours,
    deductions = deductions,
    netSalary = netSalary,
    createdBy = createdBy
)
