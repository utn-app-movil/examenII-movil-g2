package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.repository.IBaseRepository

import cr.ac.utn.examenI.domain.model.DashModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import cr.ac.utn.examenI.data.repository.DashRepository
import cr.ac.utn.examenI.data.remote.DashApiService
import cr.ac.utn.examenI.data.remote.ApiClient
class DashViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<DashModel> {
    val  repository: IBaseRepository<DashEntity>

    init {
        val db = AppDatabase.getInstance(application)
        val dao = db.dashDao()
        val catalogDao = db.dashCatalogDao()
        val userSessionDao = db.userSessionDao()
        val api = ApiClient.createService(DashApiService::class.java)
        repository = DashRepository(dao, catalogDao, userSessionDao, api)
    }
    override val itemsFlow: Flow<List<DashModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): DashModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: DashModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}
