
package cr.ac.utn.examenI.data.repository

import android.util.Log
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class TrainRepository(
    private val dao: TrainDao,
    private val catalogDao: TrainCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: TrainApiService
) : IBaseRepository<TrainEntity> {

    private val trainings =
        MutableStateFlow<List<TrainEntity>>(emptyList())

    override fun getAllFlow(): Flow<List<TrainEntity>> {
        return trainings
    }

    override suspend fun getById(id: String): TrainEntity? {
        try {
            val response = api.getAll()

            if (response.isSuccessful) {
                val items = response.body()?.data.orEmpty()

                return items.find { it.recordId == id }
            }

        } catch (e: Exception) {
            Log.e("TRAIN_ERROR", "Error loading training", e)
        }

        return null
    }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()

            if (response.isSuccessful) {
                val catalog = response.body()?.data

                val courses = catalog?.courses?.map {
                    TrainCourseCatalogEntity(
                        it.id,
                        it.name,
                        it.hours
                    )
                } ?: emptyList()

                val grades = catalog?.minimumGrade?.map {
                    TrainMinimumGradeCatalogEntity(
                        it.id,
                        it.minGrade
                    )
                } ?: emptyList()

                catalogDao.saveCourses(courses)
                catalogDao.saveMinimumGrades(grades)
            }

        } catch (e: Exception) {
            Log.e("TRAIN_ERROR", "Error loading catalog", e)
        }

        return catalogDao.getCourses().map { it.name }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()

            if (response.isSuccessful) {

                val minimumGrade = getMinimumGrade()

                trainings.value = response.body()?.data.orEmpty().map { item ->

                    val status = when {
                        minimumGrade == null -> "NO DISPONIBLE"
                        item.grade >= minimumGrade -> "APROBADO"
                        else -> "REPROBADO"
                    }

                    item.copy(status = status)
                }

            } else {
                Log.e(
                    "TRAIN_ERROR",
                    response.errorBody()?.string().orEmpty()
                )
            }

        } catch (e: Exception) {
            Log.e("TRAIN_ERROR", "Error loading trainings", e)
        }
    }

    override suspend fun save(
        item: TrainEntity,
        isNew: Boolean
    ): Boolean {
        try {
            val session = userSessionDao.getSession()
                ?: return false

            val data = mapOf<String, Any>(
                "id" to item.id,
                "name" to item.name,
                "firstName" to item.firstName,
                "lastName" to item.lastName,
                "phone" to item.phone.toString(),
                "email" to item.email,
                "address" to item.address,
                "courseName" to item.courseName,
                "instructor" to item.instructor,
                "hours" to item.hours,
                "grade" to item.grade,
                "status" to item.status,
                "completionDate" to item.completionDate,
                "createdBy" to session.userId
            )

            val response = if (isNew) {
                api.create(data)
            } else {
                api.update(item.recordId, data)
            }

            if (!response.isSuccessful) {
                Log.e(
                    "TRAIN_ERROR",
                    response.errorBody()?.string().orEmpty()
                )
                return false
            }

            syncList()
            return true

        } catch (e: Exception) {
            Log.e("TRAIN_ERROR", "Error saving training", e)
            return false
        }
    }

    suspend fun validateDuplicates(
        id: String,
        courses: List<String>,
        recordId: String
    ): String? {

        try {
            val response = api.getAll()

            if (!response.isSuccessful) {
                return "No se pudieron verificar los cursos."
            }

            val items = response.body()?.data.orEmpty()
            val grades = catalogDao.getMinimumGrades()
            val minimumGrade = grades.firstOrNull()?.minGrade
                ?: return "No se encontro la nota minima."

            for (course in courses) {

                val duplicate = items.any {
                    it.id == id &&
                            it.courseName == course &&
                            it.grade >= minimumGrade &&
                            it.recordId != recordId
                }

                if (duplicate) {
                    return "El participante ya aprobo el curso: $course"
                }
            }

            return null

        } catch (e: Exception) {
            Log.e("TRAIN_ERROR", "Error validating duplicates", e)
            return "No se pudieron verificar los cursos."
        }
    }
    suspend fun getCourseHours(courseName: String): Int {
        return catalogDao.getCourses()
            .firstOrNull { it.name == courseName }
            ?.hours ?: 0
    }

    suspend fun getMinimumGrade(): Double? {
        return catalogDao.getMinimumGrades()
            .firstOrNull()?.minGrade
    }

    override suspend fun delete(id: String): Boolean {
        try {
            val response = api.delete(id)

            if (!response.isSuccessful) {
                Log.e(
                    "TRAIN_ERROR",
                    response.errorBody()?.string().orEmpty()
                )
                return false
            }

            syncList()
            return true

        } catch (e: Exception) {
            Log.e("TRAIN_ERROR", "Error deleting training", e)
            return false
        }
    }
}
