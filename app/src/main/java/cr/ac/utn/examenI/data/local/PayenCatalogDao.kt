package cr.ac.utn.examenI.data.local

import cr.ac.utn.examenI.data.local.entities.*

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface PayenCatalogDao {
    @Query("SELECT * FROM tbl_aseguradoras ORDER BY name ASC")
    suspend fun getInsurers(): List<PayenInsurerCatalogEntity>

    @Query("SELECT * FROM tbl_coberturas_base WHERE insurer = :insurer LIMIT 1")
    suspend fun getBaseCoverage(insurer: String): PayenBaseCoverageCatalogEntity?

    @Upsert
    suspend fun upsertInsurers(items: List<PayenInsurerCatalogEntity>)

    @Upsert
    suspend fun upsertBaseCoverages(items: List<PayenBaseCoverageCatalogEntity>)
}
