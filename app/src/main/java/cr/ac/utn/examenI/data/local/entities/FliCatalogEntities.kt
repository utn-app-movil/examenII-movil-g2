package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_aeropuertos")
data class FliAirportCatalogEntity(
    @PrimaryKey val code: String = "",
    val name: String = "",
    val city: String = "",
    val country: String = ""
)

@Entity(tableName = "tbl_aerolineas")
data class FliAirlineCatalogEntity(
    @PrimaryKey val code: String = "",
    val name: String = ""
)
