package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.EveVenueCatalogEntity

@Dao
interface EveCatalogDao {
    @Upsert
    suspend fun upsertVenues(venues: List<EveVenueCatalogEntity>)

    @Query("SELECT * FROM tbl_sedes_eventos ORDER BY name")
    suspend fun getVenues(): List<EveVenueCatalogEntity>
}
