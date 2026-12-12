package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.RentPropertyCatalogEntity

@Dao
interface RentCatalogDao {
    @Query("SELECT * FROM tbl_propiedades")
    suspend fun getAllProperties(): List<RentPropertyCatalogEntity>

    @Upsert
    suspend fun upsertAll(properties: List<RentPropertyCatalogEntity>)
}