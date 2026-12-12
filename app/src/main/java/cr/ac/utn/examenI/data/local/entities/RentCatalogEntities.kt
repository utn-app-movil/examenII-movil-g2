package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_propiedades")
data class RentPropertyCatalogEntity(
    @PrimaryKey val code: String = "",
    val name: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val type: String = ""
)
