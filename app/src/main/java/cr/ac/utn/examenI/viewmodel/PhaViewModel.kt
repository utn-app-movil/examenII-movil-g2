package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.repository.IBaseRepository

import cr.ac.utn.examenI.domain.model.PhaModel
import kotlinx.coroutines.flow.Flow
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import kotlinx.coroutines.flow.map

class PhaViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<PhaModel> {

    private val repository: IBaseRepository<PhaEntity> =
        RepositoryFactory.getPhaRepository(application)

    override val itemsFlow: Flow<List<PhaModel>> =
        repository.getAllFlow().map { list ->
            list.map { it.toDomain() }
        }
    override suspend fun getById(id: String): PhaModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: PhaModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
