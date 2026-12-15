package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class PayRepository(
    private val dao: PayDao,
    private val catalogDao: PayCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: PayApiService
) : IBaseRepository<PayEntity> {
    override fun getAllFlow(): Flow<List<PayEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): PayEntity? = dao.getById(id)
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val catalogData = response.body()?.data
            if (response.isSuccessful && catalogData != null) {
                catalogData.positions?.let { positions ->
                    val entities = positions.map { PayPositionCatalogEntity(it.id, it.name, it.overtimeRate) }
                    catalogDao.insertPositions(entities)
                }
                catalogData.legalDeductions?.let { deductions ->
                    val entities = deductions.map { PayLegalDeductionCatalogEntity(it.code, it.name, it.percentage, it.active) }
                    catalogDao.insertLegalDeductions(entities)
                }
                return catalogData.positions?.map { it.name } ?: emptyList()
            }
        } catch (e: Exception) { e.printStackTrace() }
        try {
            val local = catalogDao.getPositions()
            if (local.isNotEmpty()) {
                return local.map { it.name }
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
    override suspend fun save(item: PayEntity, isNew: Boolean): Boolean {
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
