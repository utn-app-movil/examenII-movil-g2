package cr.ac.utn.examenI.data.repository

import android.util.Log
import cr.ac.utn.examenI.data.local.MarkCatalogDao
import cr.ac.utn.examenI.data.local.MarkDao
import cr.ac.utn.examenI.data.local.UserSessionDao
import cr.ac.utn.examenI.data.local.entities.MarkBudgetLimitCatalogEntity
import cr.ac.utn.examenI.data.local.entities.MarkChannelCatalogEntity
import cr.ac.utn.examenI.data.local.entities.MarkEntity
import cr.ac.utn.examenI.data.remote.MarkApiService
import kotlinx.coroutines.flow.Flow

class MarkRepository(
    private val dao: MarkDao,
    private val catalogDao: MarkCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: MarkApiService
) : IBaseRepository<MarkEntity> {

    override fun getAllFlow(): Flow<List<MarkEntity>> = dao.getAllFlow()

    override suspend fun getById(id: String): MarkEntity? = dao.getById(id)

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val catalog = response.body()?.data
            if (response.isSuccessful && catalog != null) {
                val channels = catalog.channels.orEmpty()
                val limits = catalog.budgetLimits.orEmpty()
                catalogDao.upsertChannels(channels.map { MarkChannelCatalogEntity(it.id, it.name) })
                catalogDao.upsertBudgetLimits(limits.map { MarkBudgetLimitCatalogEntity(it.channel, it.maxBudget) })
            }
        } catch (e: Exception) {
            Log.e(TAG, "fetchCatalog failed", e)
        }
        return catalogDao.getChannels().map { it.name }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                dao.upsertAll(data)
            }
        } catch (e: Exception) {
            Log.e(TAG, "syncList failed", e)
        }
    }

    override suspend fun save(item: MarkEntity, isNew: Boolean): Boolean {
        return try {
            val session = userSessionDao.getSession()
            val createdByUserId = session?.userId ?: "USR-001"
            val recordId = item.recordId.ifBlank { item.id.orEmpty() }
            val payload = item.copy(createdBy = createdByUserId)

            val response = if (isNew) api.create(payload) else api.update(recordId, payload)
            if (response.isSuccessful) {
                val updated = response.body()?.data ?: payload
                dao.upsert(updated)
                syncList()
                true
            } else {
                Log.e(TAG, "save rejected: ${response.code()} ${response.errorBody()?.string()}")
                dao.upsert(payload)
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "save failed", e)
            dao.upsert(item)
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            val response = api.delete(id)
            if (response.isSuccessful) {
                dao.deleteById(id)
                syncList()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            Log.e(TAG, "delete failed", e)
            dao.deleteById(id)
            false
        }
    }

    private companion object {
        const val TAG = "MarkRepository"
    }
}