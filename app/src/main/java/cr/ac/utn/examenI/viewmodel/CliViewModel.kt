package cr.ac.utn.examenI.viewmodel


import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.repository.CliRepository
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory

import cr.ac.utn.examenI.domain.model.CliModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CliViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<CliModel> {
    private val repository: CliRepository =
        RepositoryFactory.getCliRepository(application) as CliRepository

    override val itemsFlow: Flow<List<CliModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): CliModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: CliModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)

    suspend fun isCorporateIdDuplicated(corporateId: String, excludingRecordId: String?): Boolean =
        repository.isCorporateIdDuplicated(corporateId, excludingRecordId)
}
