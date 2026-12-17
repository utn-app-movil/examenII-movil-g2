package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.repository.BidRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.BidModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BidViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<BidModel> {
    private val repository = RepositoryFactory.getBidRepository(application) as BidRepository
    val bidError: String? get() = repository.bidLastError

    override val itemsFlow: Flow<List<BidModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): BidModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: BidModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)

    suspend fun bidGetArticles() = repository.bidGetArticles()
    suspend fun bidGetIncrements() = repository.bidGetIncrements()
    suspend fun bidGetAll(): List<BidModel>? = repository.bidGetAll()?.map { it.toDomain() }
}
