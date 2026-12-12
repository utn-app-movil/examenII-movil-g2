package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.entities.EnsCompanyCatalogEntity
import cr.ac.utn.examenI.data.local.entities.EnsInsuranceTypeCatalogEntity
import cr.ac.utn.examenI.data.remote.toDto
import cr.ac.utn.examenI.data.repository.EnsRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.EnsModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EnsViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<EnsModel> {
    private val repository: EnsRepository = RepositoryFactory.getEnsRepository(application)

    val lastMessage: String?
        get() = repository.lastMessage

    override val itemsFlow: Flow<List<EnsModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): EnsModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: EnsModel, isNew: Boolean): Boolean = repository.save(item.toDto(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)

    suspend fun isPolicyNumDuplicated(policyNum: String, recordId: String): Boolean =
        repository.isPolicyNumDuplicated(policyNum, recordId)

    suspend fun getCompanies(): List<EnsCompanyCatalogEntity> = repository.getCompanies()

    suspend fun getInsuranceTypes(): List<EnsInsuranceTypeCatalogEntity> = repository.getInsuranceTypes()
}
