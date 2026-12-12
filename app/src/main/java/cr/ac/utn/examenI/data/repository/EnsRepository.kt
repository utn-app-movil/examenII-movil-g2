package cr.ac.utn.examenI.data.repository

import com.google.gson.Gson
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import retrofit2.Response

class EnsRepository(
    private val catalogDao: EnsCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: EnsApiService
) : IBaseRepository<EnsDto> {

    private val items = MutableStateFlow<List<EnsDto>>(emptyList())

    var lastMessage: String? = null
        private set

    override fun getAllFlow(): Flow<List<EnsDto>> = items

    override suspend fun getById(id: String): EnsDto? {
        lastMessage = null
        return try {
            loadSession()
            val response = api.getById(id)
            if (response.isSuccessful) response.body()?.data
            else { lastMessage = readError(response); null }
        } catch (e: Exception) { onConnectionError(e); null }
    }

    override suspend fun fetchCatalog(): List<String> {
        lastMessage = null
        try {
            loadSession()
            val response = api.getCatalog()
            val catalog = response.body()?.data
            if (response.isSuccessful && catalog != null) {
                catalog.companies?.let { list ->
                    catalogDao.upsertCompanies(list.map { EnsCompanyCatalogEntity(code = it.code, name = it.name) })
                }
                catalog.insuranceTypes?.let { list ->
                    catalogDao.upsertInsuranceTypes(list.map { EnsInsuranceTypeCatalogEntity(id = it.id, name = it.name, minPremium = it.minPremium) })
                }
            } else {
                lastMessage = readError(response)
            }
        } catch (e: Exception) { onConnectionError(e) }
        return catalogDao.getCompanies().map { it.name }
    }

    override suspend fun syncList() {
        lastMessage = null
        try {
            loadSession()
            val response = api.getAll(null)
            if (response.isSuccessful) items.value = response.body()?.data.orEmpty()
            else lastMessage = readError(response)
        } catch (e: Exception) { onConnectionError(e) }
    }

    override suspend fun save(item: EnsDto, isNew: Boolean): Boolean {
        lastMessage = null
        return try {
            val session = loadSession()
            if (session == null) {
                lastMessage = NO_SESSION_MESSAGE
                return false
            }
            val body = item.copy(createdBy = session.userId)
            val response = if (isNew) api.create(body) else api.update(body.recordId, body)
            if (!response.isSuccessful) lastMessage = readError(response)
            response.isSuccessful
        } catch (e: Exception) { onConnectionError(e); false }
    }

    override suspend fun delete(id: String): Boolean {
        lastMessage = null
        return try {
            loadSession()
            val response = api.delete(id)
            if (!response.isSuccessful) lastMessage = readError(response)
            response.isSuccessful
        } catch (e: Exception) { onConnectionError(e); false }
    }

    suspend fun isPolicyNumDuplicated(policyNum: String, recordId: String): Boolean {
        return try {
            loadSession()
            val response = api.getAll(policyNum)
            response.isSuccessful && response.body()?.data.orEmpty().any {
                it.policyNum.equals(policyNum, ignoreCase = true) && it.recordId != recordId
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getCompanies(): List<EnsCompanyCatalogEntity> = catalogDao.getCompanies()

    suspend fun getInsuranceTypes(): List<EnsInsuranceTypeCatalogEntity> = catalogDao.getInsuranceTypes()

    private suspend fun loadSession(): UserSessionEntity? {
        val session = userSessionDao.getSession()
        if (session != null && ApiClient.authToken.isNullOrEmpty()) ApiClient.authToken = session.token
        return session
    }

    private fun readError(response: Response<*>): String {
        return try {
            val error = Gson().fromJson(response.errorBody()?.string(), ApiResponse::class.java)
            val details = (error?.data as? List<*>).orEmpty()
                .mapNotNull { it as? Map<*, *> }
                .joinToString("\n") { "${it["field"]}: ${it["message"]}" }
            listOf(error?.message.orEmpty(), details).filter { it.isNotBlank() }
                .joinToString("\n")
                .ifBlank { "HTTP ${response.code()}" }
        } catch (e: Exception) {
            "HTTP ${response.code()}"
        }
    }

    private fun onConnectionError(e: Exception) {
        e.printStackTrace()
        lastMessage = CONNECTION_ERROR_MESSAGE
    }

    companion object {
        private const val NO_SESSION_MESSAGE = "No hay una sesión activa. Inicie sesión nuevamente."
        private const val CONNECTION_ERROR_MESSAGE = "No se pudo conectar con el servidor."
    }
}
