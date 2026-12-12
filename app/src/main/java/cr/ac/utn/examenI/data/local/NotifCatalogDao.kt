package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.NotifPriorityCatalogEntity

@Dao
interface NotifCatalogDao {
    @Query("SELECT * From tbl_prioridades")
    suspend fun getAll(): List<NotifPriorityCatalogEntity>

    @Upsert
    suspend fun upsertAll(items: List<NotifPriorityCatalogEntity>)
}

