
package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.TrainCourseCatalogEntity
import cr.ac.utn.examenI.data.local.entities.TrainMinimumGradeCatalogEntity

@Dao
interface TrainCatalogDao {

    @Upsert
    suspend fun saveCourses(courses: List<TrainCourseCatalogEntity>)

    @Query("SELECT * FROM tbl_cursos")
    suspend fun getCourses(): List<TrainCourseCatalogEntity>

    @Upsert
    suspend fun saveMinimumGrades(grades: List<TrainMinimumGradeCatalogEntity>)

    @Query("SELECT * FROM tbl_nota_minima")
    suspend fun getMinimumGrades(): List<TrainMinimumGradeCatalogEntity>
}
