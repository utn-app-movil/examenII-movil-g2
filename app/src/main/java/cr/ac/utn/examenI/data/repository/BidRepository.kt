package cr.ac.utn.examenI.data.repository

import android.util.Log
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import retrofit2.Response
import java.io.IOException

class BidRepository(
    private val dao: BidDao, // no se usa: las ofertas van directo al API
    private val catalogDao: BidCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: BidApiService
) : IBaseRepository<BidEntity> {

    private val bidItems = MutableStateFlow<List<BidEntity>>(emptyList())

    var bidLastError: String? = null
        private set

    override fun getAllFlow(): Flow<List<BidEntity>> = bidItems

    override suspend fun getById(id: String): BidEntity? = bidCall {
        bidOk(api.getById(id))?.data ?: throw IOException("Oferta no encontrada")
    }

    suspend fun bidGetAll(): List<BidEntity>? = bidCall { bidRequestAll() }

    override suspend fun syncList() {
        bidCall { bidItems.value = bidRequestAll() }
    }

    override suspend fun fetchCatalog(): List<String> {
        bidCall {
            val catalog = bidOk(api.getCatalog())?.data ?: throw IOException("Catálogo vacío")
            catalogDao.bidReplaceCatalog(
                catalog.articles.orEmpty().map { BidArticleCatalogEntity(it.code, it.name, it.basePrice) },
                catalog.minimumIncrements.orEmpty().map { BidMinIncrementCatalogEntity(it.articleCode, it.minIncrement) }
            )
        }
        return catalogDao.bidGetArticles().map { it.code }
    }

    suspend fun bidGetArticles() = catalogDao.bidGetArticles()
    suspend fun bidGetIncrements() = catalogDao.bidGetIncrements()

    override suspend fun save(item: BidEntity, isNew: Boolean): Boolean = bidCall {
        val userId = userSessionDao.getSession()?.userId
            ?: throw IllegalStateException("No hay sesión activa")
        val body = item.copy(createdBy = userId)
        if (isNew) {
            bidOk(api.create(body))
        } else {
            require(body.recordId.isNotBlank()) { "La oferta no tiene recordId" }
            bidOk(api.update(body.recordId, body))
        }
        true
    } ?: false

    override suspend fun delete(id: String): Boolean = bidCall {
        bidOk(api.delete(id))
        true
    } ?: false

    private suspend fun bidRequestAll(): List<BidEntity> =
        bidOk(api.getAll())?.data ?: throw IOException("Respuesta sin datos")

    private fun <T> bidOk(response: Response<T>): T? {
        if (!response.isSuccessful) {
            throw IOException("HTTP ${response.code()} ${response.errorBody()?.string().orEmpty().take(150)}")
        }
        return response.body()
    }

    private suspend fun <T> bidCall(block: suspend () -> T): T? {
        bidLastError = null
        return try {
            if (ApiClient.authToken.isNullOrEmpty()) {
                ApiClient.authToken = userSessionDao.getSession()?.token
            }
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("BidRepository", "Error en operación de ofertas", e)
            bidLastError = e.message ?: "Error de conexión"
            null
        }
    }
}