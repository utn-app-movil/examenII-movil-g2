package cr.ac.utn.examenI.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tbl_articulos")
data class BidArticleCatalogEntity(
    @PrimaryKey val code: String = "",
    val name: String = "",
    val basePrice: Double = 0.0
)

@Entity(tableName = "tbl_incremento_minimo")
data class BidMinIncrementCatalogEntity(
    @PrimaryKey val articleCode: String = "",
    val minIncrement: Double = 0.0
)
