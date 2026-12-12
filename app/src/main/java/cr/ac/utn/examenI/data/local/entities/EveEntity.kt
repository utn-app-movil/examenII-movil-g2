package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import cr.ac.utn.examenI.domain.model.EveModel
import com.google.gson.annotations.SerializedName

@Entity(tableName = "tbl_events")
data class EveEntity(
    @PrimaryKey val recordId: String = "",
    val id: String = "",
    val name: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val institution: String = "",
    val venue: String = "",
    @SerializedName("seatNum")
    val seatNumber: String = "",
    val eventType: String = "",
    @SerializedName("dateTime")
    val eventDateTime: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val createdBy: String = ""
) {
    fun toDomain() = EveModel(
        recordId = recordId ?: id ?: "",
        id = id ?: recordId ?: "",
        name = name ?: "",
        firstName = firstName ?: "",
        lastName = lastName ?: "",
        phone = phone.toIntOrNull() ?: 0,
        email = email ?: "",
        address = address ?: "",
        institution = institution ?: "",
        venue = venue ?: "",
        seatNumber = seatNumber ?: "",
        eventType = eventType ?: "",
        eventDateTime = eventDateTime ?: "",
        province = province ?: "",
        canton = canton ?: "",
        district = district ?: "",
        createdBy = createdBy ?: ""
    )
}

fun EveModel.toEntity() = EveEntity(
    recordId = if (!recordId.isNullOrEmpty()) recordId else (id ?: ""),
    id = id ?: "",
    name = name ?: "",
    firstName = firstName ?: "",
    lastName = lastName ?: "",
    phone = phone.toString(),
    email = email ?: "",
    address = address ?: "",
    institution = institution ?: "",
    venue = venue ?: "",
    seatNumber = seatNumber ?: "",
    eventType = eventType ?: "",
    eventDateTime = eventDateTime ?: "",
    province = province ?: "",
    canton = canton ?: "",
    district = district ?: "",
    createdBy = createdBy ?: ""
)
