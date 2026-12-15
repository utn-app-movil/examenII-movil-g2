package cr.ac.utn.examenI.data.repository

import cr.ac.utn.examenI.data.local.entities.ExchBankCatalogEntity
import cr.ac.utn.examenI.data.local.entities.ExchCurrencyCatalogEntity
import cr.ac.utn.examenI.data.local.entities.ExchEntity
import cr.ac.utn.examenI.data.local.entities.ExchExchangeRateCatalogEntity
import kotlinx.coroutines.flow.Flow

/**
 * Exchange repository. It extends the base contract because IBaseRepository only returns
 * Boolean/List<String>, which cannot carry the API error messages or the catalog tables.
 */
interface IExchRepository : IBaseRepository<ExchEntity> {
    fun getRatesFlow(): Flow<List<ExchExchangeRateCatalogEntity>>
    fun getCurrenciesFlow(): Flow<List<ExchCurrencyCatalogEntity>>
    fun getBanksFlow(): Flow<List<ExchBankCatalogEntity>>

    suspend fun syncCatalog(): ExchResult<Unit>
    suspend fun syncExchanges(): ExchResult<Unit>
    suspend fun saveExchange(item: ExchEntity, isNew: Boolean): ExchResult<ExchEntity>
    suspend fun deleteExchange(recordId: String): ExchResult<Unit>

    suspend fun existsSameExchange(personId: String, dateTime: String, excludedRecordId: String): Boolean
    suspend fun getDailyLimit(currency: String): Double?
    suspend fun getDailyTotal(personId: String, currency: String, day: String, excludedRecordId: String): Double
}
