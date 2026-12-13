package cr.ac.utn.examenI.data.repository

import android.util.Log
import com.google.gson.Gson
import com.google.gson.JsonParseException
import cr.ac.utn.examenI.data.local.ExchCatalogDao
import cr.ac.utn.examenI.data.local.ExchDao
import cr.ac.utn.examenI.data.local.UserSessionDao
import cr.ac.utn.examenI.data.local.entities.ExchBankCatalogEntity
import cr.ac.utn.examenI.data.local.entities.ExchCurrencyCatalogEntity
import cr.ac.utn.examenI.data.local.entities.ExchEntity
import cr.ac.utn.examenI.data.local.entities.ExchExchangeRateCatalogEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.ApiResponse
import cr.ac.utn.examenI.data.remote.ExchApiService
import cr.ac.utn.examenI.data.remote.ExchRequestDto
import cr.ac.utn.examenI.util.ExchConstants
import kotlinx.coroutines.flow.Flow
import retrofit2.Response
import java.io.IOException

class ExchRepository(
    private val dao: ExchDao,
    private val catalogDao: ExchCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: ExchApiService
) : IExchRepository {

    private suspend fun ensureToken() {
        val session = userSessionDao.getSession()
        if (session != null && session.token.isNotEmpty()) {
            ApiClient.authToken = session.token
        }
    }

    override fun getAllFlow(): Flow<List<ExchEntity>> = dao.getAllFlow()
    override fun getRatesFlow() = catalogDao.getRatesFlow()
    override fun getCurrenciesFlow() = catalogDao.getCurrenciesFlow()
    override fun getBanksFlow() = catalogDao.getBanksFlow()

    /** The id used by the screens is the API recordId (the person id can repeat). */
    override suspend fun getById(id: String): ExchEntity? = dao.getByRecordId(id)

    /** Downloads the catalog into Room and returns the stored currency codes. */
    override suspend fun fetchCatalog(): List<String> {
        syncCatalog()
        return catalogDao.getCurrencyCodes()
    }

    override suspend fun syncList() {
        syncExchanges()
    }

    override suspend fun save(item: ExchEntity, isNew: Boolean): Boolean =
        saveExchange(item, isNew) is ExchResult.Success

    override suspend fun delete(id: String): Boolean =
        deleteExchange(id) is ExchResult.Success

    override suspend fun syncCatalog(): ExchResult<Unit> {
        ensureToken()
        return when (val result = execute { api.getCatalog() }) {
            is ExchResult.Success -> {
                val catalog = result.data
                if (catalog == null) {
                    ExchResult.Failure(reason = ExchFailureReason.INVALID_RESPONSE)
                } else {
                    catalogDao.replaceCatalog(
                        rates = catalog.exchangeRates.orEmpty()
                            .map { ExchExchangeRateCatalogEntity(it.code, it.name, it.rate) },
                        currencies = catalog.currencies.orEmpty()
                            .map { ExchCurrencyCatalogEntity(it.code, it.name, it.symbol, it.dailyLimit) },
                        banks = catalog.banks.orEmpty()
                            .map { ExchBankCatalogEntity(it.code, it.name) }
                    )
                    ExchResult.Success(Unit)
                }
            }
            is ExchResult.Failure -> result
        }
    }

    override suspend fun syncExchanges(): ExchResult<Unit> {
        ensureToken()
        return when (val result = execute { api.getAll() }) {
            is ExchResult.Success -> {
                val remote = result.data
                if (remote == null) {
                    ExchResult.Failure(reason = ExchFailureReason.INVALID_RESPONSE)
                } else {
                    dao.replaceAll(remote.map { it.toEntity() })
                    ExchResult.Success(Unit)
                }
            }
            is ExchResult.Failure -> result
        }
    }

    /** Sends the change to the API first; Room is only updated with what the server accepted. */
    override suspend fun saveExchange(item: ExchEntity, isNew: Boolean): ExchResult<ExchEntity> {
        ensureToken()
        val userId = userSessionDao.getSession()?.userId ?: "USR-022"
        val request = item.toRequest(userId)
        return when (val result = execute {
            if (isNew) api.create(request) else api.update(item.recordId, request)
        }) {
            is ExchResult.Success -> {
                val saved = result.data?.toEntity()
                if (saved == null) {
                    ExchResult.Failure(reason = ExchFailureReason.INVALID_RESPONSE)
                } else {
                    dao.upsert(saved)
                    ExchResult.Success(saved)
                }
            }
            is ExchResult.Failure -> result
        }
    }

    override suspend fun deleteExchange(recordId: String): ExchResult<Unit> {
        ensureToken()
        return when (val result = execute { api.delete(recordId) }) {
            is ExchResult.Success -> {
                dao.deleteByRecordId(recordId)
                ExchResult.Success(Unit)
            }
            is ExchResult.Failure -> {
                if (result.httpStatus == ExchConstants.HTTP_NOT_FOUND) {
                    dao.deleteByRecordId(recordId)
                    ExchResult.Success(Unit)
                } else {
                    result
                }
            }
        }
    }

    override suspend fun existsSameExchange(
        personId: String,
        dateTime: String,
        excludedRecordId: String
    ): Boolean = dao.countSameExchange(personId, dateTime, excludedRecordId) > 0

    override suspend fun getDailyLimit(currency: String): Double? =
        catalogDao.getCurrency(currency)?.dailyLimit

    override suspend fun getDailyTotal(
        personId: String,
        currency: String,
        day: String,
        excludedRecordId: String
    ): Double = dao.sumDailyAmount(personId, currency, day, excludedRecordId)

    private fun ExchEntity.toRequest(userId: String) = ExchRequestDto(
        id = id,
        name = name,
        firstName = firstName,
        lastName = lastName,
        phone = phone.toString(),
        email = email,
        address = address,
        amountToExchange = amountToExchange,
        currencyType = currencyType,
        bank = bank,
        dateTime = exchangeDateTime,
        createdBy = userId
    )

    private suspend fun <T> execute(call: suspend () -> Response<ApiResponse<T>>): ExchResult<T?> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                ExchResult.Success(response.body()?.data)
            } else {
                parseFailure(response)
            }
        } catch (e: IOException) {
            Log.e(TAG, "Network error", e)
            ExchResult.Failure(reason = ExchFailureReason.NETWORK)
        } catch (e: JsonParseException) {
            Log.e(TAG, "Malformed response", e)
            ExchResult.Failure(reason = ExchFailureReason.INVALID_RESPONSE)
        }
    }

    private fun parseFailure(response: Response<*>): ExchResult.Failure {
        val rawBody = try {
            response.errorBody()?.string()
        } catch (e: IOException) {
            null
        }
        val parsed = try {
            gson.fromJson(rawBody, ApiResponse::class.java)
        } catch (e: JsonParseException) {
            null
        }
        return ExchResult.Failure(
            code = parsed?.responseCode,
            message = parsed?.message,
            httpStatus = response.code()
        )
    }

    private companion object {
        const val TAG = "ExchRepository"
        val gson = Gson()
    }
}
