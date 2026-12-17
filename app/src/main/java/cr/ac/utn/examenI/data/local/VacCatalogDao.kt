package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.VacBoosterIntervalCatalogEntity
import cr.ac.utn.examenI.data.local.entities.VacVaccineCatalogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VacCatalogDao {
    @Query("SELECT * FROM tbl_catalogo_vacunas ORDER BY name")
    fun getVaccinesFlow(): Flow<List<VacVaccineCatalogEntity>>

    @Query("SELECT * FROM tbl_catalogo_vacunas ORDER BY name")
    suspend fun getVaccines(): List<VacVaccineCatalogEntity>

    @Query("SELECT * FROM tbl_intervalo_refuerzo")
    fun getBoosterIntervalsFlow(): Flow<List<VacBoosterIntervalCatalogEntity>>

    @Upsert
    suspend fun upsertVaccines(items: List<VacVaccineCatalogEntity>)

    @Upsert
    suspend fun upsertBoosterIntervals(items: List<VacBoosterIntervalCatalogEntity>)
}