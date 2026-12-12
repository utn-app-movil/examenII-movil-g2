package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_empresas_destino")
data class ProdTargetCompanyCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = ""
)
