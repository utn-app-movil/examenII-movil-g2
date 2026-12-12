package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.LibBranchCatalogEntity

@Dao
interface LibCatalogDao {
    @Query("SELECT * FROM tbl_sedes_biblioteca")
    suspend fun getAll(): List<LibBranchCatalogEntity>

    @Upsert
    suspend fun upsertAll(entities: List<LibBranchCatalogEntity>)
}
