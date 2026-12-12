package cr.ac.utn.examenI.data.repository

import android.util.Log
import cr.ac.utn.examenI.data.local.SinCatalogDao
import cr.ac.utn.examenI.data.local.UserSessionDao
import cr.ac.utn.examenI.data.local.entities.SinBankCatalogEntity
import cr.ac.utn.examenI.data.local.entities.SinEntity
import cr.ac.utn.examenI.data.local.entities.SinLimitCatalogEntity
import cr.ac.utn.examenI.data.remote.SinApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class SinRepository(
    private val catalogDao: SinCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: SinApiService
) : IBaseRepository<SinEntity> {

    private val items = MutableStateFlow<List<SinEntity>>(emptyList())

    override fun getAllFlow(): Flow<List<SinEntity>> = items

    override suspend fun getById(id: String): SinEntity? {
        val response = safeCall { api.getById(id) }
        return if (response?.isSuccessful == true) response.body()?.data else null
    }

    override suspend fun fetchCatalog(): List<String> {
        safeCall {
            val response = api.getCatalog()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                catalogDao.upsertBanks(data.banks.orEmpty().map { SinBankCatalogEntity(it.code, it.name) })
                catalogDao.upsertLimits(data.limits.orEmpty().map { SinLimitCatalogEntity(it.code, it.description, it.amount) })
            }
        }
        return catalogDao.getBanks().map { it.name }
    }

    suspend fun getDailyLimit(): Double? = catalogDao.getLimit("DIARIO")?.amount

    override suspend fun syncList() {
        val response = safeCall { api.getAll() }
        val data = response?.body()?.data
        if (response?.isSuccessful == true && data != null) items.value = data
    }

    override suspend fun save(item: SinEntity, isNew: Boolean): Boolean {
        val userId = userSessionDao.getSession()?.userId.orEmpty()
        val payload = item.copy(createdBy = userId)
        val response = safeCall {
            if (isNew) api.create(payload) else api.update(payload.recordId, payload)
        }
        return response?.isSuccessful == true
    }

    override suspend fun delete(id: String): Boolean {
        val response = safeCall { api.delete(id) }
        return response?.isSuccessful == true
    }

    private suspend fun <T> safeCall(block: suspend () -> T): T? = try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.e(TAG, "Sinpe request failed", e)
        null
    }

    private companion object {
        const val TAG = "SinRepository"
    }
}
