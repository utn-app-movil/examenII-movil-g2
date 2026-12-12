package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.LibModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LibViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<LibModel> {
    val repository: IBaseRepository<LibEntity> = RepositoryFactory.getLibRepository(application)

    override val itemsFlow: Flow<List<LibModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): LibModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: LibModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
