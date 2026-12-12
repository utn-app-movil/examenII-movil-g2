package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_empresas_aseguradoras")
data class EnsCompanyCatalogEntity(
    @PrimaryKey val code: String = "",
    val name: String = ""
)

@Entity(tableName = "tbl_tipos_seguro")
data class EnsInsuranceTypeCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val minPremium: Double = 0.0
)
