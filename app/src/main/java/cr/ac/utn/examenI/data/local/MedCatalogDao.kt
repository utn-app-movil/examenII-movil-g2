package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.MedDrugCatalogEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class MedCatalogDao {
    @Query("SELECT * FROM tbl_farmacos ORDER BY name")
    abstract fun getAllFlow(): Flow<List<MedDrugCatalogEntity>>

    @Query("SELECT * FROM tbl_farmacos ORDER BY name")
    abstract suspend fun getAll(): List<MedDrugCatalogEntity>

    @Upsert
    abstract suspend fun upsertAll(drugs: List<MedDrugCatalogEntity>)

    @Query("DELETE FROM tbl_farmacos")
    abstract suspend fun deleteAll()

    @Transaction
    open suspend fun replaceAll(drugs: List<MedDrugCatalogEntity>) {
        deleteAll()
        upsertAll(drugs)
    }
}