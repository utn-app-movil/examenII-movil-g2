package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rent_catalogs")
data class RentCatalogEntity(
    @PrimaryKey val code: String = "",
    val category: String = "",
    val description: String = "",
    val numericValue: Double? = null
)
