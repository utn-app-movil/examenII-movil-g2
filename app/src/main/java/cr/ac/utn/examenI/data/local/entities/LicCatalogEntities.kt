package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_tipos_licencia")
data class LicLicenseTypeCatalogEntity(
    @PrimaryKey val code: String = "",
    val name: String = ""
)

@Entity(tableName = "tbl_vigencia_anos")
data class LicValidityYearCatalogEntity(
    @PrimaryKey val licenseType: String = "",
    val years: Int = 0
)
