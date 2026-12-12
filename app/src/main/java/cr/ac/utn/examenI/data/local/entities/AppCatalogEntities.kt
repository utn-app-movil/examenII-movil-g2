package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_especialidades")
data class AppSpecialtyCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = ""
)

@Entity(tableName = "tbl_doctores")
data class AppDoctorCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val specialtyId: String = "",
    val specialty: String = ""
)
