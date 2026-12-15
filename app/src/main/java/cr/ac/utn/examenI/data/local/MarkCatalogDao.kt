package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.MarkBudgetLimitCatalogEntity
import cr.ac.utn.examenI.data.local.entities.MarkChannelCatalogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MarkCatalogDao {
    @Query("SELECT * FROM tbl_canales_difusion ORDER BY name ASC")
    fun getChannelsFlow(): Flow<List<MarkChannelCatalogEntity>>

    @Query("SELECT * FROM tbl_canales_difusion ORDER BY name ASC")
    suspend fun getChannels(): List<MarkChannelCatalogEntity>

    @Query("SELECT * FROM tbl_limites_presupuesto WHERE channel = :channel LIMIT 1")
    suspend fun getBudgetLimit(channel: String): MarkBudgetLimitCatalogEntity?

    @Upsert
    suspend fun upsertChannels(items: List<MarkChannelCatalogEntity>)

    @Upsert
    suspend fun upsertBudgetLimits(items: List<MarkBudgetLimitCatalogEntity>)
}