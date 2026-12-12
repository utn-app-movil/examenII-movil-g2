package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.ShipContainerTypeCatalogEntity
import cr.ac.utn.examenI.data.local.entities.ShipTransportProductCatalogEntity

@Dao
interface ShipCatalogDao {
    @Query("SELECT * FROM tbl_tipos_contenedor")
    suspend fun getContainerTypes(): List<ShipContainerTypeCatalogEntity>

    @Query("SELECT * FROM tbl_productos_transporte")
    suspend fun getProducts(): List<ShipTransportProductCatalogEntity>

    @Upsert
    suspend fun upsertContainerTypes(items: List<ShipContainerTypeCatalogEntity>)

    @Upsert
    suspend fun upsertProducts(items: List<ShipTransportProductCatalogEntity>)
}