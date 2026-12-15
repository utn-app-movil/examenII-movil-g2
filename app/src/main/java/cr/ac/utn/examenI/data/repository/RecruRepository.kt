package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import android.util.Log
import org.json.JSONObject

class RecruRepository(
    private val dao: RecruDao,
    private val catalogDao: RecruCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: RecruApiService
) : IBaseRepository<RecruEntity> {

    private val items = MutableStateFlow<List<RecruEntity>>(emptyList())

    var errorMessage = ""

    override fun getAllFlow(): Flow<List<RecruEntity>> = items

    override suspend fun getById(id: String): RecruEntity? {
        try {
            val response = api.getById(id)

            if (response.isSuccessful) {
                return response.body()?.data
            }

            return null

        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val catalog = response.body()?.data

            if (response.isSuccessful && catalog != null) {

                val vacancies = catalog.vacancies?.map {
                    RecruVacancyCatalogEntity(
                        it.id,
                        it.name,
                        it.requiredDegree
                    )
                } ?: emptyList()

                val degrees = catalog.academicDegrees?.map {
                    RecruAcademicDegreeCatalogEntity(
                        it.id,
                        it.name,
                        it.level
                    )
                } ?: emptyList()

                catalogDao.upsertVacancies(vacancies)
                catalogDao.upsertAcademicDegrees(degrees)
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return catalogDao.getVacancies().map { it.name }
    }

    suspend fun getAcademicDegrees(): List<String> {
        return catalogDao.getAcademicDegrees().map { it.name }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()

            if (response.isSuccessful && response.body()?.data != null) {
                items.value = response.body()!!.data!!
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(item: RecruEntity, isNew: Boolean): Boolean {

        errorMessage = ""

        try {
            val session = userSessionDao.getSession() ?: return false

            val response = api.getAll()

            if (!response.isSuccessful || response.body()?.data == null) {
                errorMessage = "No se pudieron verificar los registros."
                return false
            }

            val records = response.body()?.data.orEmpty()

            for (record in records) {

                if (record.id == item.id) {

                    if (isNew || record.recordId != item.recordId) {

                        if (!record.name.trim().equals(item.name.trim(), ignoreCase = true) ||
                            !record.firstName.trim().equals(item.firstName.trim(), ignoreCase = true) ||
                            !record.lastName.trim().equals(item.lastName.trim(), ignoreCase = true)) {

                            errorMessage = "Esta cédula pertenece a otra persona."
                            return false
                        }
                    }
                }
            }

            val data = mapOf(
                "id" to item.id,
                "applicantName" to item.name,
                "firstName" to item.firstName,
                "lastName" to item.lastName,
                "phone" to item.phone.toString(),
                "email" to item.email,
                "address" to item.address,
                "position" to item.positionApplied,
                "academicDegree" to item.degree,
                "expYears" to item.yearsExperience,
                "status" to item.status,
                "createdBy" to session.userId
            )

            val res = if (isNew) {
                api.create(data)
            } else {
                api.update(item.recordId, data)
            }

            Log.d("RECRU", "HTTP: ${res.code()}")

            if (res.isSuccessful) {
                syncList()
                return true
            } else {

                val error = res.errorBody()?.string()

                Log.d("RECRU", "Error: $error")

                if (!error.isNullOrEmpty()) {
                    val json = JSONObject(error)
                    errorMessage = json.optString("message")
                }

                return false
            }

        } catch (e: Exception) {
            Log.e("RECRU", "Error saving record", e)
            return false
        }
    }

    override suspend fun delete(id: String): Boolean {
        try {
            Log.d("RECRU", "ID to delete: $id")

            val response = api.delete(id)

            Log.d("RECRU", "DELETE HTTP: ${response.code()}")
            Log.d("RECRU", "DELETE Error: ${response.errorBody()?.string()}")

            if (response.isSuccessful) {
                syncList()
                return true
            }

            return false

        } catch (e: Exception) {
            Log.e("RECRU", "Error deleting record", e)
            return false
        }
    }
}