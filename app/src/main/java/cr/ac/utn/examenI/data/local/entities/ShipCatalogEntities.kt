package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_tipos_contenedor")
data class ShipContainerTypeCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val refrigerated: Boolean = false,
    val minTemp: Double = 0.0,
    val maxTemp: Double = 0.0,
    val maxWeightKg: Double = 0.0
)
@Entity(tableName = "tbl_productos_transporte")
data class ShipTransportProductCatalogEntity(
    @PrimaryKey val id: String = "",
    val name: String = "",
    val requiresRefrigeration: Boolean = false
)