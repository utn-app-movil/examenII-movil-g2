package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class CliRepository(
    private val dao: CliDao,
    private val catalogDao: CliCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: CliApiService
) : IBaseRepository<CliEntity> {
    override fun getAllFlow(): Flow<List<CliEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): CliEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val services = response.body()?.data?.services ?: emptyList()
            if (services.isNotEmpty()) {
                val entities = services.map {
                    CliServiceCatalogEntity(id = it.id, name = it.name, checkBox = it.checkBox)
                }
                catalogDao.upsertServices(entities)
                return services.map { it.name }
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
    override suspend fun save(item: CliEntity, isNew: Boolean): Boolean {
        val session = userSessionDao.getSession()
        val itemWithUser = item.copy(createdBy = session?.userId ?: "")
        try {
            val res = if (isNew) api.create(itemWithUser) else api.update(itemWithUser.recordId, itemWithUser)
            val updated = res.body()?.data ?: itemWithUser
            dao.upsert(updated)
            return true
        } catch (e: Exception) { e.printStackTrace(); dao.upsert(item); return true }
    }
    override suspend fun delete(id: String): Boolean {
        try { api.delete(id) } catch (e: Exception) { e.printStackTrace() }
        dao.deleteById(id)
        return true
    }

    suspend fun isCorporateIdDuplicated(corporateId: String, excludingRecordId: String?): Boolean {
        val existing = dao.getByCorporateId(corporateId) ?: return false
        return existing.recordId != excludingRecordId
    }
}

