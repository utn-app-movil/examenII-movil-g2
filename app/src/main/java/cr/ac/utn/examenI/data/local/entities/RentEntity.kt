package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.RentModel

@Entity(tableName = "tbl_rentals")
data class RentEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val propertyCode: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val monthlyRent: Double = 0.0,
    val deposit: Double = 0.0,
    val contractMonths: Int = 0,
    val startDate: String = "",
    val endDate: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = RentModel(
        recordId = if (recordId.isNotEmpty()) recordId else id,
        id = if (id.isNotEmpty()) id else recordId,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone,
        email = email,
        address = address,
        propertyCode = propertyCode,
        province = province,
        canton = canton,
        district = district,
        monthlyRent = monthlyRent,
        deposit = deposit,
        contractMonths = contractMonths,
        startDate = startDate,
        endDate = endDate,
        createdBy = createdBy
    )
}

fun RentModel.toEntity() = RentEntity(
    recordId = if (recordId.isNotEmpty()) recordId else id,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone,
    email = email,
    address = address,
    propertyCode = propertyCode,
    province = province,
    canton = canton,
    district = district,
    monthlyRent = monthlyRent,
    deposit = deposit,
    contractMonths = contractMonths,
    startDate = startDate,
    endDate = endDate,
    createdBy = createdBy
)