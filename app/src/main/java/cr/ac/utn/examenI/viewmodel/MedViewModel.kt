package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.entities.toEntity
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.MedApiService
import cr.ac.utn.examenI.data.repository.MedRepository
import cr.ac.utn.examenI.domain.model.MedModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MedViewModel(private val repository: MedRepository) : ViewModel(), IBaseViewModel<MedModel> {

    override val itemsFlow: Flow<List<MedModel>> =
        repository.getAllFlow().map { list -> list.map { it.toDomain() } }

    val drugsFlow: Flow<List<String>> = repository.getDrugsFlow()

    val lastErrorMessage: String? get() = repository.lastErrorMessage

    override suspend fun getById(id: String): MedModel? = repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()

    override suspend fun syncList() = repository.syncList()

    override suspend fun save(item: MedModel, isNew: Boolean): Boolean =
        repository.save(item.toEntity(), isNew)

    override suspend fun delete(id: String): Boolean = repository.delete(id)
}

class MedViewModelFactory(private val application: Application) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(MedViewModel::class.java)) {
            "Unknown ViewModel class: ${modelClass.name}"
        }
        val database = AppDatabase.getInstance(application)
        val repository = MedRepository(
            database.medDao(),
            database.medCatalogDao(),
            database.userSessionDao(),
            ApiClient.createService(MedApiService::class.java)
        )
        return MedViewModel(repository) as T
    }
}