package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_servicios")
data class CliServiceCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val checkBox: String = ""
)
