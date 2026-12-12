package cr.ac.utn.examenI.data.repository

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import retrofit2.Response


data class VacApiError(val code: String = "", val message: String = "")


class VacRepository(
    @Suppress("unused") private val dao: VacDao,
    private val catalogDao: VacCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: VacApiService
) : IBaseRepository<VacEntity> {

    private val items = MutableStateFlow<List<VacEntity>>(emptyList())

    var lastError: VacApiError? = null
        private set

    override fun getAllFlow(): Flow<List<VacEntity>> = items.asStateFlow()

    override suspend fun getById(id: String): VacEntity? {
        ensureToken()
        try {
            val response = api.getById(id)
            if (response.isSuccessful) return response.body()?.data
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return items.value.firstOrNull { it.recordId.equals(id, ignoreCase = true) }
    }


    override suspend fun fetchCatalog(): List<String> {
        ensureToken()
        try {
            val response = api.getCatalog()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                catalogDao.upsertVaccines(
                    data.vaccines.orEmpty().map { VacVaccineCatalogEntity(it.id, it.name, it.totalDoses) }
                )
                catalogDao.upsertBoosterIntervals(
                    data.boosterIntervals.orEmpty().map { VacBoosterIntervalCatalogEntity(it.vaccine, it.months) }
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return catalogDao.getVaccines().map { it.name }
    }


    override suspend fun syncList() {
        ensureToken()
        try {
            val response = api.getAll()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) items.value = data
            else if (!response.isSuccessful) lastError = parseError(response)
        } catch (e: Exception) {
            e.printStackTrace()
            lastError = VacApiError("NETWORK_ERROR", e.message.orEmpty())
        }
    }


    override suspend fun save(item: VacEntity, isNew: Boolean): Boolean {
        lastError = null
        ensureToken()
        val userId = userSessionDao.getSession()?.userId
        if (userId.isNullOrEmpty()) {
            lastError = VacApiError("SESSION_NOT_FOUND")
            return false
        }
        return try {
            val body = item.toRequest(userId)
            val response = if (isNew) api.create(body) else api.update(item.recordId, body)
            if (response.isSuccessful) {
                val saved = response.body()?.data
                if (saved != null) upsertLocal(saved) else syncList()
                true
            } else {
                lastError = parseError(response)
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            lastError = VacApiError("NETWORK_ERROR", e.message.orEmpty())
            false
        }
    }


    override suspend fun delete(id: String): Boolean {
        lastError = null
        ensureToken()
        return try {
            val response = api.delete(id)
            if (response.isSuccessful) {
                items.update { list -> list.filterNot { it.recordId.equals(id, ignoreCase = true) } }
                true
            } else {
                lastError = parseError(response)
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            lastError = VacApiError("NETWORK_ERROR", e.message.orEmpty())
            false
        }
    }

    // ---------------------------------------------------------------- helpers

    private suspend fun ensureToken() {
        if (ApiClient.authToken.isNullOrEmpty()) {
            ApiClient.authToken = userSessionDao.getSession()?.token
        }
    }

    private fun upsertLocal(entity: VacEntity) {
        items.update { list ->
            if (list.any { it.recordId == entity.recordId }) {
                list.map { if (it.recordId == entity.recordId) entity else it }
            } else {
                list + entity
            }
        }
    }

    private fun VacEntity.toRequest(userId: String) = VacRequestDto(
        id = id.trim(),
        patientName = patientName.trim(),
        firstName = firstName.trim(),
        lastName = lastName.orEmpty().trim(),
        phone = phone.orEmpty().trim(),
        email = email.orEmpty().trim(),
        address = address.orEmpty().trim(),
        vaccineName = vaccineName,
        appliedDoses = appliedDoses,
        nextDoseDate = nextDoseDate?.takeIf { it.isNotBlank() },
        createdBy = userId
    )

    private fun JsonObject.stringOrEmpty(key: String): String =
        get(key)?.takeIf { it.isJsonPrimitive }?.asString.orEmpty()

    /** Reads { data, responseCode, message } from an error body; VALIDATION_ERROR carries [{field,message}]. */
    private fun <T> parseError(response: Response<T>): VacApiError {
        val fallback = VacApiError("HTTP_${response.code()}", response.message())
        return try {
            val json = JsonParser.parseString(response.errorBody()?.string().orEmpty()).asJsonObject
            val details = json.get("data")
                ?.takeIf { it.isJsonArray }
                ?.asJsonArray
                ?.mapNotNull { element ->
                    element.takeIf { it.isJsonObject }?.asJsonObject?.let {
                        "${it.stringOrEmpty("field")}: ${it.stringOrEmpty("message")}"
                    }
                }
                ?.joinToString("\n")
                .orEmpty()
            VacApiError(
                code = json.stringOrEmpty("responseCode"),
                message = listOf(json.stringOrEmpty("message"), details)
                    .filter { it.isNotBlank() }
                    .joinToString("\n")
            )
        } catch (e: Exception) {
            fallback
        }
    }
}