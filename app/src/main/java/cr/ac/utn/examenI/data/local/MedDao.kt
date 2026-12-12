package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.MedEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class MedDao {
    @Query("SELECT * FROM tbl_medications ORDER BY dateTime DESC")
    abstract fun getAllFlow(): Flow<List<MedEntity>>

    @Query("SELECT * FROM tbl_medications WHERE recordId = :recordId LIMIT 1")
    abstract suspend fun getById(recordId: String): MedEntity?

    @Upsert
    abstract suspend fun upsert(entity: MedEntity)

    @Upsert
    abstract suspend fun upsertAll(entities: List<MedEntity>)

    @Query("DELETE FROM tbl_medications WHERE recordId = :recordId")
    abstract suspend fun deleteById(recordId: String)

    @Query("DELETE FROM tbl_medications")
    abstract suspend fun deleteAll()

    @Transaction
    open suspend fun replaceAll(entities: List<MedEntity>) {
        deleteAll()
        upsertAll(entities)
    }
}