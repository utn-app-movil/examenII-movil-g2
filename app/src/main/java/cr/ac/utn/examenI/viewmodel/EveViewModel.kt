package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.data.repository.EveRepository

import cr.ac.utn.examenI.domain.model.EveModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map


class EveViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<EveModel> {
    private val repository =
        RepositoryFactory.getEveRepository(application) as EveRepository

    override val itemsFlow: Flow<List<EveModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): EveModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: EveModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)

    suspend fun getLocalVenues(): List<String> =
        repository.getLocalVenues()

}


