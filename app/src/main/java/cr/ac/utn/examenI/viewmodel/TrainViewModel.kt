
package cr.ac.utn.examenI.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.ApiClient
import cr.ac.utn.examenI.data.remote.TrainApiService
import cr.ac.utn.examenI.data.repository.TrainRepository
import cr.ac.utn.examenI.domain.model.TrainModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TrainViewModel(application: Application) :
    AndroidViewModel(application), IBaseViewModel<TrainModel> {

    private val database = AppDatabase.getInstance(application)

    private val repository = TrainRepository(
        database.trainDao(),
        database.trainCatalogDao(),
        database.userSessionDao(),
        ApiClient.createService(TrainApiService::class.java)
    )

    override val itemsFlow: Flow<List<TrainModel>> =
        repository.getAllFlow().map { list ->
            list.map { it.toDomain() }
        }

    override suspend fun getById(id: String): TrainModel? =
        repository.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> =
        repository.fetchCatalog()

    override suspend fun syncList() =
        repository.syncList()

    override suspend fun save(
        item: TrainModel,
        isNew: Boolean
    ): Boolean =
        repository.save(item.toEntity(), isNew)

    override suspend fun delete(id: String): Boolean =
        repository.delete(id)

    suspend fun validateDuplicates(
        id: String,
        courses: List<String>,
        recordId: String
    ): String? {
        return repository.validateDuplicates(
            id,
            courses,
            recordId
        )
    }
    suspend fun getCourseHours(courseName: String): Int {
        return repository.getCourseHours(courseName)
    }

    suspend fun getMinimumGrade(): Double? {
        return repository.getMinimumGrade()
    }
}
