package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.CliServiceCatalogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CliCatalogDao {
    @Query("SELECT * FROM tbl_servicios")
    fun getAllServicesFlow(): Flow<List<CliServiceCatalogEntity>>

    @Upsert
    suspend fun upsertServices(items: List<CliServiceCatalogEntity>)
}
