package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_aseguradoras")
data class PayenInsurerCatalogEntity(
    @PrimaryKey val code: String = "",
    val name: String = ""
)

@Entity(tableName = "tbl_coberturas_base")
data class PayenBaseCoverageCatalogEntity(
    @PrimaryKey val insurer: String = "",
    val minCoverage: Double = 0.0,
    val minPremium: Double = 0.0
)
