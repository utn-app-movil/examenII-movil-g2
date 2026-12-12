package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.InvRepository
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.InvApiService
import cr.ac.utn.examenI.domain.model.InvModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class InvViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<InvModel> {

    private val db = AppDatabase.getInstance(application)

    private val repository = InvRepository(
        db.invDao(),
        db.invCatalogDao(),
        db.userSessionDao(),
        ApiClient.createService(InvApiService::class.java)
    )

    override val itemsFlow: Flow<List<InvModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): InvModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    suspend fun getLocalSuppliers(): List<String> =
        repository.getLocalSuppliers()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: InvModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}