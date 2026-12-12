package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class ShipRepository(
    private val dao: ShipDao,
    private val catalogDao: ShipCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: ShipApiService
) : IBaseRepository<ShipEntity> {
    override fun getAllFlow(): Flow<List<ShipEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): ShipEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val list = response.body()?.data?.containerTypes?.map { it.name } ?: emptyList()
            if (list.isNotEmpty()) {
                return list
            }
        } catch (e: Exception) { e.printStackTrace() }
        return emptyList()
    }
    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) dao.upsertAll(response.body()!!.data!!)
        } catch (e: Exception) { e.printStackTrace() }
    }
    override suspend fun save(item: ShipEntity, isNew: Boolean): Boolean {
        try {
            val res = if (isNew) api.create(item) else api.update(item.recordId, item)
            val updated = res.body()?.data ?: item
            dao.upsert(updated)
            return true
        } catch (e: Exception) { e.printStackTrace(); dao.upsert(item); return true }
    }
    override suspend fun delete(id: String): Boolean {
        try { api.delete(id) } catch (e: Exception) { e.printStackTrace() }
        dao.deleteById(id)
        return true
    }
}
