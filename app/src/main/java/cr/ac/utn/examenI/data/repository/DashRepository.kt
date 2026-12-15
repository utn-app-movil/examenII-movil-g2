package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class DashRepository(
    private val dao: DashDao,
    private val catalogDao: DashCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: DashApiService
) : IBaseRepository<DashEntity> {
    override fun getAllFlow(): Flow<List<DashEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): DashEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            if (response.isSuccessful && response.body()?.data != null) {
                val catalogData = response.body()!!.data!!
                catalogData.contributionTypes?.let { list ->
                    val entities = list.map { DashContributionTypeCatalogEntity(id = it.id, name = it.name) }
                    catalogDao.upsertContributionTypes(entities)
                }
                catalogData.fiscalYears?.let { list ->
                    val entities = list.map { DashFiscalYearCatalogEntity(year = it.year, active = it.active) }
                    catalogDao.upsertFiscalYears(entities)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return catalogDao.getContributionTypes().map { it.name }
    }
    override suspend fun syncList() {
        try { val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) {
                dao.upsertAll(response.body()!!.data!!)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    override suspend fun save(item: DashEntity, isNew: Boolean): Boolean {
        try {
            val session = userSessionDao.getSession()
            val userId = session?.userId ?: item.createdBy
            val finalRecordId = if (isNew && item.recordId.isBlank()) {
                UUID.randomUUID().toString()
            } else if (item.recordId.isNotBlank()) { item.recordId
            } else {
                item.id
            }
            val entityToSave = item.copy(
                recordId = finalRecordId,
                createdBy = userId
            )
            val res = if (isNew) api.create(entityToSave) else api.update(entityToSave.recordId, entityToSave)
            val updated = res.body()?.data ?: entityToSave
            dao.upsert(updated)
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            dao.upsert(item)
            return true
        }
    }
    override suspend fun delete(id: String): Boolean {
        try { api.delete(id)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        dao.deleteById(id)
        return true
    }
}