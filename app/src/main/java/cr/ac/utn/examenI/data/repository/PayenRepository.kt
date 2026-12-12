package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class PayenRepository(
    private val dao: PayenDao,
    private val catalogDao: PayenCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: PayenApiService
) : IBaseRepository<PayenEntity> {
    override fun getAllFlow(): Flow<List<PayenEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): PayenEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                catalogDao.upsertInsurers(data.insurers.orEmpty().map { PayenInsurerCatalogEntity(it.code, it.name) })
                catalogDao.upsertBaseCoverages(data.baseCoverages.orEmpty().map { PayenBaseCoverageCatalogEntity(it.insurer, it.minCoverage, it.minPremium) })
            }
        } catch (e: Exception) { e.printStackTrace() }
        return getInsurers().map { it.name }
    }
    suspend fun getInsurers() = catalogDao.getInsurers()
    suspend fun getBaseCoverage(insurer: String) = catalogDao.getBaseCoverage(insurer)
    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) dao.upsertAll(response.body()!!.data!!)
        } catch (e: Exception) { e.printStackTrace() }
    }
    override suspend fun save(item: PayenEntity, isNew: Boolean): Boolean {
        try {
            val session = userSessionDao.getSession() ?: return false
            val newItem = item.copy(createdBy = session.userId)
            val res = if (isNew) api.create(newItem) else api.update(newItem.recordId, newItem)
            val updated = res.body()?.data

            if (res.isSuccessful && updated != null) {
                dao.upsert(updated)
                return true
            }
            return false
        } catch (e: Exception) { e.printStackTrace(); return false }
    }
    override suspend fun delete(id: String): Boolean {
        try {
            val res = api.delete(id)
            if (res.isSuccessful) {
                dao.deleteById(id)
                return true
            }
            return false
        } catch (e: Exception) { e.printStackTrace(); return false }
    }
}