package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.SinBankCatalogEntity
import cr.ac.utn.examenI.data.local.entities.SinLimitCatalogEntity

@Dao
interface SinCatalogDao {
    @Query("SELECT * FROM tbl_bancos_sinpe ORDER BY name")
    suspend fun getBanks(): List<SinBankCatalogEntity>

    @Query("SELECT * FROM tbl_limites_sinpe WHERE code = :code LIMIT 1")
    suspend fun getLimit(code: String): SinLimitCatalogEntity?

    @Upsert
    suspend fun upsertBanks(items: List<SinBankCatalogEntity>)

    @Upsert
    suspend fun upsertLimits(items: List<SinLimitCatalogEntity>)
}
