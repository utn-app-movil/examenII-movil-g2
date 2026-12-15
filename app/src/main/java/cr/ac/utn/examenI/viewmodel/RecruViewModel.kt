package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.repository.RecruRepository
import cr.ac.utn.examenI.domain.model.RecruModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecruViewModel(application: Application) :
    AndroidViewModel(application), IBaseViewModel<RecruModel> {

    private val db = AppDatabase.getInstance(application)

    private val repository = RecruRepository(
        db.recruDao(),
        db.recruCatalogDao(),
        db.userSessionDao(),
        ApiClient.createService(RecruApiService::class.java)
    )

    override val itemsFlow: Flow<List<RecruModel>> =
        repository.getAllFlow().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun getById(id: String): RecruModel? =
        repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> =
        repository.fetchCatalog()

    suspend fun getAcademicDegrees(): List<String> =
        repository.getAcademicDegrees()

    fun getErrorMessage(): String =
        repository.errorMessage

    override suspend fun syncList() =
        repository.syncList()

    override suspend fun save(item: RecruModel, isNew: Boolean): Boolean =
        repository.save(item.toEntity(), isNew)

    override suspend fun delete(id: String): Boolean =
        repository.delete(id)
}