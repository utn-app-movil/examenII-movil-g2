package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class NotifRepository(
    private val dao: NotifDao,
    private val catalogDao: NotifCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: NotifApiService
) : IBaseRepository<NotifEntity> {
    private val items = MutableStateFlow<List<NotifEntity>>(emptyList())

    override fun getAllFlow(): Flow<List<NotifEntity>> = items
    private suspend fun findByKey(key: String): NotifEntity? {
        syncList()
        return items.value.firstOrNull { it.id == key || it.recordId == key }
    }

    override suspend fun getById(id: String): NotifEntity? = findByKey(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val priorities = response.body()?.data?.priorities
            if (response.isSuccessful && !priorities.isNullOrEmpty()) {
                catalogDao.upsertAll(priorities.map { NotifPriorityCatalogEntity(it.id, it.name) })
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return catalogDao.getAll().map { it.name }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful) items.value = response.body()?.data ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(item: NotifEntity, isNew: Boolean): Boolean {
        return try {
            val existing = findByKey(item.id)
            if (isNew && existing != null) return false   // duplicated sender id
            if (!isNew && existing == null) return false  // nothing to update
            val userId = userSessionDao.getSession()?.userId.orEmpty()
            val body = item.copy(recordId = existing?.recordId ?: item.id, createdBy = userId)
            val response = if (isNew) api.create(body) else api.update(body.recordId, body)
            response.isSuccessful
        } catch (e: Exception) { e.printStackTrace(); false }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            val existing = findByKey(id) ?: return false
            api.delete(existing.recordId).isSuccessful
        } catch (e: Exception) { e.printStackTrace(); false }
    }
}
