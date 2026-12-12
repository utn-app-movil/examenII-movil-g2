package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class LibRepository(
    private val dao: LibDao,
    private val catalogDao: LibCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: LibApiService
) : IBaseRepository<LibEntity> {
    private val itemsFlowState = MutableStateFlow<List<LibEntity>>(emptyList())

    override fun getAllFlow(): Flow<List<LibEntity>> = itemsFlowState

    override suspend fun getById(id: String): LibEntity? {
        return itemsFlowState.value.find { it.id == id || it.recordId == id } ?: try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) {
                val list = response.body()!!.data!!
                itemsFlowState.value = list
                list.find { it.id == id || it.recordId == id }
            } else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val local = catalogDao.getAll()
            if (local.isNotEmpty()) {
                return local.map { it.name }
            }

            val response = api.getCatalog()
            val branches = response.body()?.data?.branches
            if (!branches.isNullOrEmpty()) {
                val entities = branches.map {
                    LibBranchCatalogEntity(id = it.id.ifEmpty { it.name }, name = it.name, maxLoanDays = it.maxLoanDays)
                }
                catalogDao.upsertAll(entities)
                return branches.map { it.name }
            }
        } catch (e: Exception) { e.printStackTrace() }
        return emptyList()
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) {
                itemsFlowState.value = response.body()!!.data!!
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    override suspend fun save(item: LibEntity, isNew: Boolean): Boolean {
        return try {
            val session = userSessionDao.getSession()
            val userId = session?.userId ?: session?.email ?: "USR-001"
            val itemWithUser = item.copy(createdBy = userId)

            val targetId = if (isNew) itemWithUser.id else itemWithUser.recordId.ifEmpty { itemWithUser.id }
            val res = if (isNew) api.create(itemWithUser) else api.update(targetId, itemWithUser)

            if (res.isSuccessful) {
                syncList()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            val res = api.delete(id)
            if (res.isSuccessful) {
                syncList()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
