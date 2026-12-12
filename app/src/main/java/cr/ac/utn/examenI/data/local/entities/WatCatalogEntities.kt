package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_tarifa_m3")
data class WatM3RateCatalogEntity(
    @PrimaryKey val province: String = "",
    val ratePerM3: Double = 0.0
)
