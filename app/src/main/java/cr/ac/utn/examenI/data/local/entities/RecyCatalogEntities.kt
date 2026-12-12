package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_materiales_reciclables")
data class RecyMaterialCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = ""
)

@Entity(tableName = "tbl_puntos_kg")
data class RecyPointsPerKgCatalogEntity(
    @PrimaryKey val material: String = "",
    val points: Int = 0
)
