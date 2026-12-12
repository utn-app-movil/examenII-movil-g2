package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_bancos_sinpe")
data class SinBankCatalogEntity(
    @PrimaryKey val code: String = "",
    val name: String = ""
)

@Entity(tableName = "tbl_limites_sinpe")
data class SinLimitCatalogEntity(
    @PrimaryKey val code: String = "",
    val description: String = "",
    val amount: Double = 0.0
)
