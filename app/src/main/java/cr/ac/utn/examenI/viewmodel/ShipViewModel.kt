package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.ShipApiService
import cr.ac.utn.examenI.data.repository.ShipRepository
import cr.ac.utn.examenI.domain.model.ShipModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ShipViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<ShipModel> {
    private val db = AppDatabase.getInstance(application)
    private val repository = ShipRepository(
        db.shipDao(),
        db.shipCatalogDao(),
        db.userSessionDao(),
        ApiClient.createService(ShipApiService::class.java)
    )

    override val itemsFlow: Flow<List<ShipModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    override suspend fun getById(id: String): ShipModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: ShipModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)

    suspend fun getContainerTypes(): List<ShipContainerTypeCatalogEntity> = repository.getContainerTypes()
    suspend fun getProducts(): List<ShipTransportProductCatalogEntity> = repository.getProducts()
    suspend fun containerExists(containerNum: String, recordId: String): Boolean =
        repository.containerExists(containerNum, recordId)
}