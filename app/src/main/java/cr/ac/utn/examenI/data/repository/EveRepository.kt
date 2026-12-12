package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class EveRepository(
    private val dao: EveDao,
    private val catalogDao: EveCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: EveApiService
) : IBaseRepository<EveEntity> {
    private val items = MutableStateFlow<List<EveEntity>>(emptyList())
    override fun getAllFlow(): Flow<List<EveEntity>> = items
    override suspend fun getById(id: String): EveEntity? {
        val response = api.getAll()
        return if (response.isSuccessful) {
            response.body()?.data?.find { it.id == id }
        } else {
            null
        }
    }
    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            if (response.isSuccessful) {
                val venues = response.body()?.data?.venues ?: emptyList()

                catalogDao.upsertVenues(venues.map {
                    EveVenueCatalogEntity(
                        id = it.id,
                        name = it.name,
                        province = it.province,
                        canton = it.canton,
                        district = it.district,
                        capacity = it.capacity
                    )
                })

                return catalogDao.getVenues().map { it.name }
            }
        } catch (e: Exception) { e.printStackTrace() }
        return emptyList()
    }

    suspend fun getLocalVenues(): List<String> {
        return catalogDao.getVenues().map { it.name }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) { items.value = response.body()!!.data!! }
        } catch (e: Exception) { e.printStackTrace() }
    }
    override suspend fun save(item: EveEntity, isNew: Boolean): Boolean {
        try {
            val userId = userSessionDao.getSession()?.userId
            if (userId.isNullOrBlank()) return false
            val itemWithUser = item.copy(createdBy = userId)
            android.util.Log.d("EVE_DEBUG", "User ID: $userId")
            android.util.Log.d("EVE_DEBUG", "CreatedBy: ${itemWithUser.createdBy}")
            val res = if (isNew)
                api.create(itemWithUser)
            else
                api.update(item.recordId, itemWithUser)
            return res.isSuccessful
        } catch (e: Exception) { e.printStackTrace()
            return false }
    }
    override suspend fun delete(id: String): Boolean {
        return try {
            api.delete(id).isSuccessful
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
