package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_catalogos_medicamentos")
data class PhaMedicationTypeCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val checkBox: String = ""
)
