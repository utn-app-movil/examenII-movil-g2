package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

// Implementatio for Flight records and Catalog managment
//Coordinates direct REST API calls with local RoomDB persistence
class FliRepository(
    private val dao: FliDao,
    private val catalogDao: FliCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: FliApiService
) : IBaseRepository<FliEntity> {
    override fun getAllFlow(): Flow<List<FliEntity>> = dao.getAllFlow()
    override suspend fun getById(id: String): FliEntity? = dao.getById(id)

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()

            if (response.isSuccessful() && response.body()?.data != null) {
                val catalogDto = response.body()!!.data!!

                val airports =catalogDto.airports?.map {
                    FliAirportCatalogEntity(
                        code = it.code,
                        name = it.name,
                        city = it.city,
                        country = it.country
                    )
                } ?: emptyList()

                val airlines =catalogDto.airlines?.map {
                    FliAirportCatalogEntity(
                        code = it.code,
                        name = it.name
                    )
                } ?: emptyList()

            if (airports.isNotEmpty()) {
                catalogDao.upserAirports(airports)
            }
                if (airlines.isNotEmpty()){
                    catalogDao.upserAirports(airlines)
                }
                return airports.map { it.name }
            }
        } catch (e: Exception) { e.printStackTrace() }
        return emptyList()
    }

    // Expose airports Flow
    fun getAirportsFlow(): Flow<List<FliAirportCatalogEntity>> = catalogDao.getAirportsFlow()

    //Expose airlines Flow
    fun getAirlinesFlow(): Flow<List<FliAirlineCatalogEntity>> = catalogDao.getAirlinesFlow()
    //Expose air

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) {
                dao.upsertAll(response.body()!!.data!!)
            }
        } catch (e: Exception) { e.printStackTrace() }
    }

    override suspend fun save(item: FliEntity, isNew: Boolean): Boolean {
       return try {
           val session = userSessionDao.getSession()
           val userId = session?.userId ?: item.createdBy
           val itemToSave = item.copy(createdBy = userId)
            val res = if (isNew) {
                api.create(itemToSave)
            }else {api.update(itemToSave.recordId.ifEmpty { itemToSave.id },itemToSave)}
            val updated = res.body()?.data ?: itemToSave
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
