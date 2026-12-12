package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "eve_catalogs")
data class EveCatalogEntity(
    @PrimaryKey val code: String = "",
    val category: String = "",
    val description: String = "",
    val numericValue: Double? = null
)
