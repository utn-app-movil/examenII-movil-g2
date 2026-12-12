package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_tipos_aporte")
data class DashContributionTypeCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = ""
)

@Entity(tableName = "tbl_ano_fiscal")
data class DashFiscalYearCatalogEntity(
    @PrimaryKey val year: Int = 0,
    val active: Boolean = false
)
