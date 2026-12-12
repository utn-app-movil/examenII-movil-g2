package cr.ac.utn.examenI.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "med_catalogs")
data class MedCatalogEntity(
    @PrimaryKey val code: String = "",
    val category: String = "",
    val description: String = "",
    val numericValue: Double? = null
)
