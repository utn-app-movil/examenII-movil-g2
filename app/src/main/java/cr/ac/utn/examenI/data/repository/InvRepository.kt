package cr.ac.utn.examenI.data.repository

import com.google.gson.Gson
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class InvRepository(
    private val dao: InvDao,
    private val catalogDao: InvCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: InvApiService
) : IBaseRepository<InvEntity> {
    private val items = MutableStateFlow<List<InvEntity>>(emptyList())

    override fun getAllFlow(): Flow<List<InvEntity>> = items
    override suspend fun getById(id: String): InvEntity? {
        try {
            val response = api.getById(id)
            val item = response.body()?.data

            if (response.isSuccessful && item != null) {
                return item
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return null
    }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val suppliers = response.body()?.data?.suppliers

            if (response.isSuccessful && suppliers != null) {
                val items = suppliers.map {
                    InvSupplierCatalogEntity(
                        id = it.id,
                        name = it.name
                    )
                }

                catalogDao.upsertAll(items)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return getLocalSuppliers()
    }

    suspend fun getLocalSuppliers(): List<String> {
        return catalogDao.getAll().map { it.name }
    }

    override suspend fun syncList() {
        val response = api.getAll()
        val data = response.body()?.data

        if (response.isSuccessful && data != null) {
            items.value = data
        } else {
            throw Exception("No se pudo consultar el inventario.")
        }
    }
    override suspend fun save(item: InvEntity, isNew: Boolean): Boolean {
        try {
            val session = userSessionDao.getSession() ?: return false

            val body = Gson().toJsonTree(
                item.copy(createdBy = session.userId)
            ).asJsonObject

            body.addProperty("phone", item.phone.toString())
            body.remove("recordId")

            val res = if (isNew) {
                api.create(body)
            } else {
                api.update(item.recordId, body)
            }

            val updated = res.body()?.data

            if (res.isSuccessful && updated != null &&
                updated.recordId.isNotBlank()) {

                return true
            }

            return false

        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }


    override suspend fun delete(id: String): Boolean {
        try {
            val response = api.delete(id)

            if (response.isSuccessful) {
                return true
            }

            return false

        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }
}
