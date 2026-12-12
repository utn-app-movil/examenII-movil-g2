package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_puestos")
data class PayPositionCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val overtimeRate: Double = 0.0
)

@Entity(tableName = "tbl_porcentajes_ley")
data class PayLegalDeductionCatalogEntity(
    @PrimaryKey val code: String = "",
    val name: String = "",
    val percentage: Double = 0.0,
    val active: Boolean = false
)
