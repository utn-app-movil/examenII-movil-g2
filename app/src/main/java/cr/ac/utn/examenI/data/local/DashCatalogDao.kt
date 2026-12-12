package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.DashContributionTypeCatalogEntity
import cr.ac.utn.examenI.data.local.entities.DashFiscalYearCatalogEntity

@Dao
interface DashCatalogDao {
    @Upsert
    suspend fun upsertContributionTypes(types: List<DashContributionTypeCatalogEntity>)
    @Query("SELECT * FROM tbl_tipos_aporte")
    suspend fun getContributionTypes(): List<DashContributionTypeCatalogEntity>
    @Upsert
    suspend fun upsertFiscalYears(years: List<DashFiscalYearCatalogEntity>)
    @Query("SELECT * FROM tbl_ano_fiscal")
    suspend fun getFiscalYears(): List<DashFiscalYearCatalogEntity>
    @Query("SELECT * FROM tbl_ano_fiscal WHERE active = 1 LIMIT 1")
    suspend fun getActiveFiscalYear(): DashFiscalYearCatalogEntity?
}