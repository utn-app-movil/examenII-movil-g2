package cr.ac.utn.examenI.viewmodel

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import cr.ac.utn.examenI.data.local.AppDatabase
import cr.ac.utn.examenI.data.local.entities.MarkEntity
import cr.ac.utn.examenI.data.local.entities.toEntity
import cr.ac.utn.examenI.data.repository.IBaseRepository
import cr.ac.utn.examenI.data.repository.RepositoryFactory
import cr.ac.utn.examenI.domain.model.MarkModel
import cr.ac.utn.examenI.util.util
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class MarkViewModel(application: Application) : AndroidViewModel(application), IBaseViewModel<MarkModel> {
    private val catalogDao = AppDatabase.getInstance(application).markCatalogDao()
    private val repository: IBaseRepository<MarkEntity> = RepositoryFactory.getMarkRepository(application)

    override val itemsFlow: Flow<List<MarkModel>> = repository.getAllFlow().map { list -> list.map { it.toDomain() } }
    val channelsFlow: Flow<List<String>> = catalogDao.getChannelsFlow().map { list -> list.map { it.name } }

    override suspend fun getById(id: String): MarkModel? = repository.getById(id)?.toDomain()
    override suspend fun fetchCatalog(): List<String> = repository.fetchCatalog()
    override suspend fun syncList() = repository.syncList()
    override suspend fun save(item: MarkModel, isNew: Boolean): Boolean = repository.save(item.toEntity(), isNew)
    override suspend fun delete(id: String): Boolean = repository.delete(id)

    suspend fun validate(item: MarkModel): String? {
        if (item.id.isBlank() || item.name.isBlank() || item.firstName.isBlank() || item.lastName.isBlank() ||
            item.campaignName.isBlank()
        ) return "Complete los campos requeridos."
        if (item.channel.isBlank()) return "Seleccione el canal de difusión."
        if (item.email.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(item.email).matches()) return "El correo electrónico no es válido."
        if (item.budget <= 0.0) return "El presupuesto debe ser mayor a cero."
        if (item.actualExpense < 0.0) return "El gasto real no puede ser negativo."

        val start = util.parseStringToDateModern(item.startDate)
        val end = util.parseStringToDateModern(item.endDate)
        if (start == null || end == null) return "Las fechas deben usar el formato yyyy-MM-dd."
        if (end.isBefore(start)) return "La fecha final debe ser igual o posterior a la fecha inicial."

        val limit = catalogDao.getBudgetLimit(item.channel)
        if (limit != null && item.budget > limit.maxBudget) return "El presupuesto excede el límite permitido para el canal (${limit.maxBudget})."

        repository.syncList()
        val isDuplicated = repository.getAllFlow().first().any {
            it.campaignName.orEmpty().equals(item.campaignName, ignoreCase = true) &&
                    it.recordId != item.recordId.ifBlank { null }
        }
        if (isDuplicated) return "Ya existe una campaña con ese nombre."
        return null
    }
}