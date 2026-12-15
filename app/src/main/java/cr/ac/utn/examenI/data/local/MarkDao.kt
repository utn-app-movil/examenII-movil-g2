package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.MarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MarkDao {
    @Query("SELECT * FROM tbl_marketing")
    fun getAllFlow(): Flow<List<MarkEntity>>

    @Query("SELECT * FROM tbl_marketing WHERE recordId = :id OR id = :id LIMIT 1")
    suspend fun getById(id: String): MarkEntity?

    @Upsert
    suspend fun upsert(entity: MarkEntity)

    @Upsert
    suspend fun upsertAll(entities: List<MarkEntity>)

    @Query("DELETE FROM tbl_marketing WHERE recordId = :id OR id = :id")
    suspend fun deleteById(id: String)
}