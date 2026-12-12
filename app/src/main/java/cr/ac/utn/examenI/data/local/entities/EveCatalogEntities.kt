package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_sedes_eventos")
data class EveVenueCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val province: String = "",
    val canton: String = "",
    val district: String = "",
    val capacity: Int = 0
)
