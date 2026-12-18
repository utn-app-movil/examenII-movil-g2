package cr.ac.utn.examenI.data.repository

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonParseException
import cr.ac.utn.examenI.data.local.MedCatalogDao
import cr.ac.utn.examenI.data.local.MedDao
import cr.ac.utn.examenI.data.local.UserSessionDao
import cr.ac.utn.examenI.data.local.entities.MedDrugCatalogEntity
import cr.ac.utn.examenI.data.local.entities.MedEntity
import cr.ac.utn.examenI.data.local.entities.UserSessionEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.ApiResponse
import cr.ac.utn.examenI.data.remote.MedApiService
import cr.ac.utn.examenI.data.remote.toEntity
import cr.ac.utn.examenI.data.remote.toRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import retrofit2.Response
import java.io.IOException

class MedRepository(
    private val dao: MedDao,
    private val catalogDao: MedCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: MedApiService
) : IBaseRepository<MedEntity> {

    private val gson = Gson()

    var lastErrorMessage: String? = null
        private set

    fun getDrugsFlow(): Flow<List<String>> =
        catalogDao.getAllFlow().map { drugs -> drugs.map { it.name } }

    override fun getAllFlow(): Flow<List<MedEntity>> = dao.getAllFlow()

    override suspend fun getById(id: String): MedEntity? = dao.getById(id)

    override suspend fun fetchCatalog(): List<String> {
        lastErrorMessage = null
        val response = safeCall { api.getCatalog() }
        if (response != null) {
            val drugs = response.body()?.data?.drugs.orEmpty().filter { it.name.isNotBlank() }
            if (response.isSuccessful && drugs.isNotEmpty()) {
                catalogDao.replaceAll(
                    drugs.map { MedDrugCatalogEntity(id = it.id.ifBlank { it.name }, name = it.name) }
                )
            } else if (!response.isSuccessful) {
                lastErrorMessage = extractMessage(response)
            }
        }
        return catalogDao.getAll().map { it.name }
    }

    override suspend fun syncList() {
        lastErrorMessage = null
        val response = safeCall { api.getAll() } ?: return
        val items = response.body()?.data
        if (response.isSuccessful && items != null) {
            dao.replaceAll(items.map { it.toEntity() })
        } else {
            lastErrorMessage = extractMessage(response)
        }
    }

    override suspend fun save(item: MedEntity, isNew: Boolean): Boolean {
        lastErrorMessage = null
        val session = currentSession() ?: return false
        val request = item.toRequest(session.userId)
        val response = safeCall {
            if (isNew) api.create(request) else api.update(item.recordId, request)
        } ?: return false
        val saved = response.body()?.data
        if (response.isSuccessful && saved != null) {
            dao.upsert(saved.toEntity())
            return true
        }
        lastErrorMessage = extractMessage(response)
        return false
    }

    override suspend fun delete(id: String): Boolean {
        lastErrorMessage = null
        currentSession() ?: return false
        val response = safeCall { api.delete(id) } ?: return false
        if (response.isSuccessful || response.code() == HTTP_NOT_FOUND) {
            dao.deleteById(id)
            return true
        }
        lastErrorMessage = extractMessage(response)
        return false
    }

    private suspend fun currentSession(): UserSessionEntity? {
        val session = userSessionDao.getSession()
        if (session != null && ApiClient.authToken.isNullOrEmpty()) {
            ApiClient.authToken = session.token
        }
        return session
    }

    private suspend fun <T> safeCall(block: suspend () -> Response<T>): Response<T>? =
        try {
            block()
        } catch (e: IOException) {
            Log.e(TAG, "Network error", e)
            null
        } catch (e: JsonParseException) {
            Log.e(TAG, "Unexpected response body", e)
            null
        }

    private fun extractMessage(response: Response<*>): String? {
        val raw = try {
            response.errorBody()?.string()
        } catch (e: IOException) {
            null
        } ?: return null
        return try {
            gson.fromJson(raw, ApiResponse::class.java)?.message?.takeIf { it.isNotBlank() }
        } catch (e: JsonParseException) {
            null
        }
    }

    private companion object {
        const val TAG = "MedRepository"
        const val HTTP_NOT_FOUND = 404
    }
}