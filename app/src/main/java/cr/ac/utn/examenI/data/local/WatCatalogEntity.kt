package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wat_catalogs")
data class WatCatalogEntity(
    @PrimaryKey val code: String = "",
    val category: String = "",
    val description: String = "",
    val numericValue: Double? = null
)
