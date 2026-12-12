package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.repository.IBaseRepository

import cr.ac.utn.examenI.domain.model.LicModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import cr.ac.utn.examenI.data.repository.RepositoryFactory

class LicViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<LicModel> {
    val repository: IBaseRepository<LicEntity> =
        RepositoryFactory.getLicRepository(application)


    override val itemsFlow: Flow<List<LicModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): LicModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: LicModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
