package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.entities.ExchBankCatalogEntity
import cr.ac.utn.examenI.data.local.entities.ExchCurrencyCatalogEntity
import cr.ac.utn.examenI.data.local.entities.ExchExchangeRateCatalogEntity
import cr.ac.utn.examenI.data.local.entities.toEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.ExchApiService
import cr.ac.utn.examenI.data.repository.ExchRepository
import cr.ac.utn.examenI.data.repository.ExchResult
import cr.ac.utn.examenI.data.repository.IExchRepository
import cr.ac.utn.examenI.domain.model.ExchModel
import cr.ac.utn.examenI.domain.validation.ExchField
import cr.ac.utn.examenI.domain.validation.ExchFormData
import cr.ac.utn.examenI.domain.validation.ExchValidationError
import cr.ac.utn.examenI.domain.validation.ExchValidationIssue
import cr.ac.utn.examenI.domain.validation.ExchValidator
import cr.ac.utn.examenI.util.ExchConstants
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime

class ExchViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<ExchModel> {

    private val repository: IExchRepository = createRepository(application)

    override val itemsFlow: Flow<List<ExchModel>> =
        repository.getAllFlow().map { list -> list.map { it.toDomain() } }

    val currencies: Flow<List<ExchCurrencyCatalogEntity>> = repository.getCurrenciesFlow()
    val banks: Flow<List<ExchBankCatalogEntity>> = repository.getBanksFlow()
    val rates: Flow<List<ExchExchangeRateCatalogEntity>> = repository.getRatesFlow()

    override suspend fun getById(id: String): ExchModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: ExchModel, isNew: Boolean): Boolean =
        repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)

    suspend fun syncCatalog(): ExchResult<Unit> = repository.syncCatalog()
    suspend fun syncExchanges(): ExchResult<Unit> = repository.syncExchanges()

    suspend fun saveExchange(item: ExchModel, isNew: Boolean): ExchResult<ExchModel> =
        viewModelScope.async {
            when (val result = repository.saveExchange(item.toEntity(), isNew)) {
                is ExchResult.Success -> ExchResult.Success(result.data.toDomain())
                is ExchResult.Failure -> result
            }
        }.await()

    suspend fun deleteExchange(recordId: String): ExchResult<Unit> =
        viewModelScope.async { repository.deleteExchange(recordId) }.await()

    suspend fun validate(form: ExchFormData, currentRecordId: String?): List<ExchValidationIssue> {
        val issues = ExchValidator.validate(form, LocalDateTime.now())
        if (issues.isNotEmpty()) return issues

        val amount = form.amountValue ?: return issues
        val excludedRecordId = currentRecordId.orEmpty()
        val extraIssues = mutableListOf<ExchValidationIssue>()

        if (repository.existsSameExchange(form.id, form.dateTime, excludedRecordId)) {
            extraIssues += ExchValidationIssue(ExchField.DATE_TIME, ExchValidationError.DUPLICATE_EXCHANGE)
        }

        val dailyLimit = repository.getDailyLimit(form.currency)
        if (dailyLimit != null && dailyLimit > 0.0) {
            val day = form.dateTime.take(ExchConstants.DATE_LENGTH)
            val alreadyExchanged = repository.getDailyTotal(form.id, form.currency, day, excludedRecordId)
            if (alreadyExchanged + amount > dailyLimit) {
                extraIssues += ExchValidationIssue(ExchField.AMOUNT, ExchValidationError.DAILY_LIMIT_EXCEEDED)
            }
        }
        return extraIssues
    }

    private fun createRepository(application: Application): IExchRepository {
        val database = AppDatabase.getInstance(application)
        return ExchRepository(
            database.exchDao(),
            database.exchCatalogDao(),
            database.userSessionDao(),
            ApiClient.createService(ExchApiService::class.java)
        )
    }
}
