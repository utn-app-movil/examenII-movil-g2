package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.entities.toEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.VacApiService
import cr.ac.utn.examenI.data.repository.VacApiError
import cr.ac.utn.examenI.data.repository.VacRepository
import cr.ac.utn.examenI.domain.model.VacModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class VacViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<VacModel> {
    private val db = AppDatabase.getInstance(application)
    private val repository = VacRepository(
        db.vacDao(),
        db.vacCatalogDao(),
        db.userSessionDao(),
        ApiClient.createService(VacApiService::class.java)
    )

    // Catalogs always come from Room (filled from the API when the activity opens)
    val vaccinesFlow = db.vacCatalogDao().getVaccinesFlow()
    val boosterIntervalsFlow = db.vacCatalogDao().getBoosterIntervalsFlow()


    val lastError: VacApiError? get() = repository.lastError

    override val itemsFlow: Flow<List<VacModel>> =
        repository.getAllFlow().map { list -> list.map { it.toDomain() } }

    override suspend fun getById(id: String): VacModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: VacModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)
}