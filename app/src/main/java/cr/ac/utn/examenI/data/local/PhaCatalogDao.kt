package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.PhaMedicationTypeCatalogEntity

@Dao
interface PhaCatalogDao {

    @Upsert
    suspend fun upsertMedicationTypes(
        items: List<PhaMedicationTypeCatalogEntity>
    )

    @Query("SELECT * FROM tbl_catalogos_medicamentos")
    suspend fun getMedicationTypes(): List<PhaMedicationTypeCatalogEntity>
}