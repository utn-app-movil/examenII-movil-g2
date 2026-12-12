package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.*

@Dao
interface RecruCatalogDao {

    @Upsert
    suspend fun upsertVacancies(items: List<RecruVacancyCatalogEntity>)

    @Upsert
    suspend fun upsertAcademicDegrees(items: List<RecruAcademicDegreeCatalogEntity>)

    @Query("SELECT * FROM tbl_vacantes")
    suspend fun getVacancies(): List<RecruVacancyCatalogEntity>

    @Query("SELECT * FROM tbl_grados_academicos")
    suspend fun getAcademicDegrees(): List<RecruAcademicDegreeCatalogEntity>
}