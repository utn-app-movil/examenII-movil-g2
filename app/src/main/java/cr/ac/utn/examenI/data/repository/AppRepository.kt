package cr.ac.utn.examenI.data.repository

import androidx.room.withTransaction
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import cr.ac.utn.examenI.domain.model.AppModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppRepository(
    private val dao: AppDao,
    private val catalogDao: MasterCatalogDao,
    private val api: AppApiService,
    private val db: AppDatabase
) : IBaseRepository<AppModel> {

    override fun getAllFlow(): Flow<List<AppModel>> =
        dao.getAllFlow().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getById(id: String): AppModel? =
        dao.getById(id)?.toDomain()

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()
            val data = response.body()?.data
            if (response.isSuccessful && data != null) {
                val specialties = data.specialties?.map { it.name } ?: emptyList()
                val doctors = data.doctors ?: emptyList()
                db.withTransaction {
                    catalogDao.clearCategory("APP_SPECIALTY")
                    catalogDao.clearCategory("APP_DOCTOR")
                    if (specialties.isNotEmpty()) {
                        catalogDao.upsertAll(specialties.map { MasterCatalogEntity(code = it, category = "APP_SPECIALTY", description = it) })
                    }
                    if (doctors.isNotEmpty()) {
                        catalogDao.upsertAll(doctors.map { MasterCatalogEntity(code = it.id, category = "APP_DOCTOR_" + it.specialty, description = it.name) })
                    }
                }
                return specialties
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return catalogDao.getByCategory("APP_SPECIALTY").map { it.description }
    }

    suspend fun getDoctors(specialty: String): List<String> {
        return catalogDao.getByCategory("APP_DOCTOR_$specialty").map { it.description }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()
            if (response.isSuccessful && response.body()?.data != null) {
                val records = response.body()!!.data!!
                val entities = records.map { record ->
                    AppEntity(
                        recordId = record.recordId.orEmpty(),
                        id = record.id,
                        name = record.name,
                        firstName = record.firstName,
                        lastName = record.lastName,
                        phone = record.phone.toIntOrNull() ?: 0,
                        email = record.email,
                        address = record.address,
                        doctorName = record.doctorName,
                        specialty = record.specialty,
                        appointmentDateTime = record.appointmentDateTime,
                        createdBy = record.createdBy
                    )
                }
                dao.upsertAll(entities)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(item: AppModel, isNew: Boolean): Boolean {
        try {
            val entity = item.toEntity()
            val record = AppRecord(
                recordId = if (entity.recordId.isEmpty()) null else entity.recordId,
                id = entity.id,
                name = entity.name,
                firstName = entity.firstName,
                lastName = entity.lastName,
                phone = entity.phone.toString(),
                email = entity.email,
                address = entity.address,
                doctorName = entity.doctorName,
                specialty = entity.specialty,
                appointmentDateTime = entity.appointmentDateTime,
                createdBy = entity.createdBy
            )
            val res = if (isNew) api.create(record) else api.update(entity.recordId, record)
            val updatedRecord = res.body()?.data
            val savedEntity = updatedRecord?.let {
                AppEntity(
                    recordId = it.recordId.orEmpty(),
                    id = it.id,
                    name = it.name,
                    firstName = it.firstName,
                    lastName = it.lastName,
                    phone = it.phone.toIntOrNull() ?: 0,
                    email = it.email,
                    address = it.address,
                    doctorName = it.doctorName,
                    specialty = it.specialty,
                    appointmentDateTime = it.appointmentDateTime,
                    createdBy = it.createdBy
                )
            } ?: entity
            dao.upsert(savedEntity)
            return true
        } catch (e: Exception) {
            e.printStackTrace()
            dao.upsert(item.toEntity())
            return true
        }
    }

    override suspend fun delete(id: String): Boolean {
        try {
            api.delete(id)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        dao.deleteById(id)
        return true
    }
}
