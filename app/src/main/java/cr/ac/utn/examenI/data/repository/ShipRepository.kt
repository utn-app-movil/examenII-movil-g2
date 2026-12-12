package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class ShipRepository(
    private val dao: ShipDao,
    private val catalogDao: ShipCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: ShipApiService
) : IBaseRepository<ShipEntity> {

    private val shipments = MutableStateFlow<List<ShipEntity>>(emptyList())

    override fun getAllFlow(): Flow<List<ShipEntity>> = shipments

    override suspend fun getById(id: String): ShipEntity? {
        try {
            return api.getById(id).body()?.data
        } catch (e: Exception) { e.printStackTrace() }
        return null
    }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val catalog = api.getCatalog().body()?.data
            if (catalog != null) {
                val types = catalog.containerTypes?.map {
                    ShipContainerTypeCatalogEntity(it.id.ifEmpty { it.name }, it.name, it.refrigerated, it.minTemp, it.maxTemp, it.maxWeightKg)
                } ?: emptyList()
                val products = catalog.transportProducts?.map {
                    ShipTransportProductCatalogEntity(it.id.ifEmpty { it.name }, it.name, it.requiresRefrigeration)
                } ?: emptyList()
                catalogDao.upsertContainerTypes(types)
                catalogDao.upsertProducts(products)
            }
        } catch (e: Exception) { e.printStackTrace() }
        return catalogDao.getContainerTypes().map { it.name }
    }

    suspend fun getContainerTypes(): List<ShipContainerTypeCatalogEntity> = catalogDao.getContainerTypes()

    suspend fun getProducts(): List<ShipTransportProductCatalogEntity> = catalogDao.getProducts()

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful) shipments.value = response.body()?.data ?: emptyList()
        } catch (e: Exception) { e.printStackTrace() }
    }

    suspend fun containerExists(containerNum: String, recordId: String): Boolean {
        try {
            val list = api.getAll().body()?.data ?: return false
            return list.any { it.containerNum.equals(containerNum, ignoreCase = true) && it.recordId != recordId }
        } catch (e: Exception) { e.printStackTrace() }
        return false
    }

    override suspend fun save(item: ShipEntity, isNew: Boolean): Boolean {
        try {
            val session = userSessionDao.getSession() ?: return false
            val body = ShipRequestDto(
                id = item.id,
                name = item.name,
                firstName = item.firstName,
                lastName = item.lastName,
                phone = item.phone,
                email = item.email,
                address = item.address,
                containerNum = item.containerNum,
                containerType = item.containerType,
                temp = item.temp,
                weight = item.weight,
                product = item.product,
                dateTime = item.dateTime,
                createdBy = session.userId
            )
            val response = if (isNew) api.create(body) else api.update(item.recordId, body)
            return response.isSuccessful
        } catch (e: Exception) { e.printStackTrace() }
        return false
    }

    override suspend fun delete(id: String): Boolean {
        try {
            val response = api.delete(id)
            if (response.isSuccessful) {
                shipments.value = shipments.value.filter { it.recordId != id }
                return true
            }
        } catch (e: Exception) { e.printStackTrace() }
        return false
    }
}