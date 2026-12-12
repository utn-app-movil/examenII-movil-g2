package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.repository.FliRepository
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory

import cr.ac.utn.examenI.domain.model.FliModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FliViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<FliModel> {

    private val fliRepo: FliRepository = RepositoryFactory.getFliRepository(application) as FliRepository
    val repository: IBaseRepository<FliEntity> = fliRepo

    override val itemsFlow: Flow<List<FliModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    val airportsFlow: Flow<List<FliAirportCatalogEntity>> = fliRepo.getAirportsFLow()
    val airlinesFlow: Flow<List<FliAirlineCatalogEntity>> = fliRepo.getAirlinesFlow()
    override suspend fun getById(id: String): FliModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: FliModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
