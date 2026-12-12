package cr.ac.utn.examenI.data.repository

import android.util.Log
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class PhaRepository(
    private val dao: PhaDao,
    private val catalogDao: PhaCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: PhaApiService
) : IBaseRepository<PhaEntity> {

    private val items = MutableStateFlow<List<PhaEntity>>(emptyList())

    override fun getAllFlow(): Flow<List<PhaEntity>> = items

    override suspend fun getById(id: String): PhaEntity? {
        return try {
            val response = api.getById(id)

            if (response.isSuccessful) {
                response.body()?.data?.toEntity()
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()

            if (response.isSuccessful) {
                val medications = response.body()?.data?.medicationTypes

                if (medications != null) {
                    val entities = medications.map {
                        PhaMedicationTypeCatalogEntity(
                            id = it.id,
                            name = it.name,
                            checkBox = it.checkBox
                        )
                    }

                    catalogDao.upsertMedicationTypes(entities)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return catalogDao.getMedicationTypes().map { it.name }
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()

            if (response.isSuccessful) {
                items.value = response.body()?.data
                    ?.map { it.toEntity() } ?: emptyList()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(
        item: PhaEntity,
        isNew: Boolean
    ): Boolean {
        return try {
            val session = userSessionDao.getSession()

            if (session == null) {
                Log.e("PHA_DEBUG", "No se encontro la sesion")
                return false
            }

            val record = item.toDto().copy(
                recordId = if (isNew) null else item.recordId,
                createdBy = session.userId
            )

            Log.d("PHA_DEBUG", "Registro nuevo: $isNew")
            Log.d("PHA_DEBUG", "Medicamentos: ${record.medicationTypes}")
            Log.d("PHA_DEBUG", "Monto: ${record.totalAmount}")
            Log.d("PHA_DEBUG", "Fecha: ${record.dateTime}")

            val response = if (isNew) {
                Log.d("PHA_DEBUG", "Ejecutando POST")
                api.create(record)
            } else {
                Log.d("PHA_DEBUG", "Ejecutando PUT")
                api.update(item.recordId, record)
            }

            Log.d("PHA_DEBUG", "HTTP: ${response.code()}")

            if (response.isSuccessful &&
                response.body()?.data != null
            ) {
                Log.d("PHA_DEBUG", "Guardado exitoso")
                syncList()
                true
            } else {
                Log.e(
                    "PHA_DEBUG",
                    "Error API: ${response.errorBody()?.string()}"
                )
                false
            }
        } catch (e: Exception) {
            Log.e("PHA_DEBUG", "Excepcion al guardar", e)
            false
        }
    }

    override suspend fun delete(id: String): Boolean {
        return try {
            val response = api.delete(id)

            if (response.isSuccessful) {
                syncList()
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}