package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.EnsCompanyCatalogEntity
import cr.ac.utn.examenI.data.local.entities.EnsInsuranceTypeCatalogEntity

@Dao
interface EnsCatalogDao {
    @Upsert
    suspend fun upsertCompanies(items: List<EnsCompanyCatalogEntity>)

    @Upsert
    suspend fun upsertInsuranceTypes(items: List<EnsInsuranceTypeCatalogEntity>)

    @Query("SELECT * FROM tbl_empresas_aseguradoras ORDER BY name ASC")
    suspend fun getCompanies(): List<EnsCompanyCatalogEntity>

    @Query("SELECT * FROM tbl_tipos_seguro ORDER BY name ASC")
    suspend fun getInsuranceTypes(): List<EnsInsuranceTypeCatalogEntity>
}
