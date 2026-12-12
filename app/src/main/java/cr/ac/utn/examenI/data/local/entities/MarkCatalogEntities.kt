package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_canales_difusion")
data class MarkChannelCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = ""
)

@Entity(tableName = "tbl_limites_presupuesto")
data class MarkBudgetLimitCatalogEntity(
    @PrimaryKey val channel: String = "",
    val maxBudget: Double = 0.0
)
