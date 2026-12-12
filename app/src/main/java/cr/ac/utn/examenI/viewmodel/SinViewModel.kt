package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.entities.toEntity
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.SinModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SinViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<SinModel> {
    private val repository = RepositoryFactory.getSinRepository(application)

    override val itemsFlow: Flow<List<SinModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): SinModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    suspend fun getDailyLimit(): Double? = repository.getDailyLimit()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: SinModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
