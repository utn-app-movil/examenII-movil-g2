package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName
import cr.ac.utn.examenI.domain.model.ExchModel

@Entity(tableName = "tbl_exchanges")
data class ExchEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: Int = 0,
    val email: String = "",
    val address: String = "",
    val exchangeRate: Double = 0.0,
    val amountToExchange: Double = 0.0,
    val currencyType: String = "",
    val bank: String = "",
    val totalAmountToPay: Double = 0.0,
    @SerializedName(value = "dateTime", alternate = ["exchangeDateTime"])
    val exchangeDateTime: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = ExchModel(
        recordId = if (recordId.isNotEmpty()) recordId else id,
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone,
        email = email,
        address = address,
        exchangeRate = exchangeRate,
        amountToExchange = amountToExchange,
        currencyType = currencyType,
        bank = bank,
        totalAmountToPay = totalAmountToPay,
        exchangeDateTime = exchangeDateTime,
        createdBy = createdBy
    )
}

fun ExchModel.toEntity() = ExchEntity(
    recordId = if (recordId.isNotEmpty()) recordId else id,
    id = id,
    name = name,
    firstName = firstName,
    lastName = lastName,
    phone = phone,
    email = email,
    address = address,
    exchangeRate = exchangeRate,
    amountToExchange = amountToExchange,
    currencyType = currencyType,
    bank = bank,
    totalAmountToPay = totalAmountToPay,
    exchangeDateTime = exchangeDateTime,
    createdBy = createdBy
)
