package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.ExchEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExchDao {
    @Query("SELECT * FROM tbl_exchanges ORDER BY exchangeDateTime DESC")
    fun getAllFlow(): Flow<List<ExchEntity>>

    @Query("SELECT * FROM tbl_exchanges WHERE recordId = :recordId LIMIT 1")
    suspend fun getByRecordId(recordId: String): ExchEntity?

    @Query("SELECT * FROM tbl_exchanges WHERE recordId = :recordId OR id = :recordId LIMIT 1")
    suspend fun getById(recordId: String): ExchEntity?

    @Upsert
    suspend fun upsert(entity: ExchEntity)

    @Upsert
    suspend fun upsertAll(entities: List<ExchEntity>)

    @Query("DELETE FROM tbl_exchanges WHERE recordId = :recordId")
    suspend fun deleteByRecordId(recordId: String)

    @Query("DELETE FROM tbl_exchanges WHERE recordId = :recordId OR id = :recordId")
    suspend fun deleteById(recordId: String)

    @Query("DELETE FROM tbl_exchanges")
    suspend fun clearAll()

    /** Same person and same date/time, ignoring the record being edited. */
    @Query(
        "SELECT COUNT(*) FROM tbl_exchanges " +
                "WHERE id = :personId AND exchangeDateTime = :dateTime AND recordId != :excludedRecordId"
    )
    suspend fun countSameExchange(personId: String, dateTime: String, excludedRecordId: String): Int

    /** Amount already exchanged by a person in one currency on one day (yyyy-MM-dd). */
    @Query(
        "SELECT COALESCE(SUM(amountToExchange), 0) FROM tbl_exchanges " +
                "WHERE id = :personId AND currencyType = :currency " +
                "AND substr(exchangeDateTime, 1, 10) = :day AND recordId != :excludedRecordId"
    )
    suspend fun sumDailyAmount(
        personId: String,
        currency: String,
        day: String,
        excludedRecordId: String
    ): Double

    /** Keeps the local table identical to the server list (removes records deleted elsewhere). */
    @Transaction
    suspend fun replaceAll(entities: List<ExchEntity>) {
        clearAll()
        upsertAll(entities)
    }
}
