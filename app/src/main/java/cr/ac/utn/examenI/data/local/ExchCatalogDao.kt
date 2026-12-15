package cr.ac.utn.examenI.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import cr.ac.utn.examenI.data.local.entities.ExchBankCatalogEntity
import cr.ac.utn.examenI.data.local.entities.ExchCurrencyCatalogEntity
import cr.ac.utn.examenI.data.local.entities.ExchExchangeRateCatalogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExchCatalogDao {
    @Query("SELECT * FROM tbl_tasas_cambio ORDER BY code")
    fun getRatesFlow(): Flow<List<ExchExchangeRateCatalogEntity>>

    @Query("SELECT * FROM tbl_tasas_cambio")
    suspend fun getExchangeRates(): List<ExchExchangeRateCatalogEntity>

    @Query("SELECT * FROM tbl_monedas ORDER BY code")
    fun getCurrenciesFlow(): Flow<List<ExchCurrencyCatalogEntity>>

    @Query("SELECT * FROM tbl_monedas")
    suspend fun getCurrencies(): List<ExchCurrencyCatalogEntity>

    @Query("SELECT * FROM tbl_bancos ORDER BY name")
    fun getBanksFlow(): Flow<List<ExchBankCatalogEntity>>

    @Query("SELECT * FROM tbl_bancos")
    suspend fun getBanks(): List<ExchBankCatalogEntity>

    @Query("SELECT * FROM tbl_monedas WHERE code = :code LIMIT 1")
    suspend fun getCurrency(code: String): ExchCurrencyCatalogEntity?

    @Query("SELECT code FROM tbl_monedas ORDER BY code")
    suspend fun getCurrencyCodes(): List<String>

    @Upsert
    suspend fun upsertExchangeRates(entities: List<ExchExchangeRateCatalogEntity>)

    @Upsert
    suspend fun upsertRates(items: List<ExchExchangeRateCatalogEntity>)

    @Upsert
    suspend fun upsertCurrencies(items: List<ExchCurrencyCatalogEntity>)

    @Upsert
    suspend fun upsertBanks(items: List<ExchBankCatalogEntity>)

    @Query("DELETE FROM tbl_tasas_cambio")
    suspend fun clearRates()

    @Query("DELETE FROM tbl_monedas")
    suspend fun clearCurrencies()

    @Query("DELETE FROM tbl_bancos")
    suspend fun clearBanks()

    /** Stores the three catalog lists together so the screen never sees a half-updated catalog. */
    @Transaction
    suspend fun replaceCatalog(
        rates: List<ExchExchangeRateCatalogEntity>,
        currencies: List<ExchCurrencyCatalogEntity>,
        banks: List<ExchBankCatalogEntity>
    ) {
        clearRates()
        clearCurrencies()
        clearBanks()
        upsertRates(rates)
        upsertCurrencies(currencies)
        upsertBanks(banks)
    }
}
