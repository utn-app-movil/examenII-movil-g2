package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_marcas")
data class VehBrandCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = ""
)

@Entity(tableName = "tbl_tipos_vehiculo")
data class VehVehicleTypeCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = ""
)
