package cr.ac.utn.examenI.data.repository

import android.util.Log
import cr.ac.utn.examenI.data.local.*
import cr.ac.utn.examenI.data.local.entities.*
import cr.ac.utn.examenI.data.remote.*
import cr.ac.utn.examenI.data.remote.catalog.*
import kotlinx.coroutines.flow.Flow

class LicRepository(
    private val dao: LicDao,
    private val catalogDao: LicCatalogDao,
    private val userSessionDao: UserSessionDao,
    private val api: LicApiService
) : IBaseRepository<LicEntity> {

    private var licenseCatalog = emptyList<LicenseTypeDto>()

    override fun getAllFlow(): Flow<List<LicEntity>> =
        dao.getAllFlow()

    override suspend fun getById(id: String): LicEntity? =
        dao.getById(id)

    override suspend fun fetchCatalog(): List<String> {
        try {
            val response = api.getCatalog()

            if (response.isSuccessful) {
                licenseCatalog =
                    response.body()?.data?.licenseTypes
                        ?: emptyList()

                return licenseCatalog.map { it.name }
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }

        return emptyList()
    }

    override suspend fun syncList() {
        try {
            val response = api.getAll()

            if (response.isSuccessful && response.body()?.data != null) {
                val list = response.body()!!.data!!
                    .map { it.toEntity() }

                dao.upsertAll(list)
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override suspend fun save(
        item: LicEntity,
        isNew: Boolean
    ): Boolean {
        try {
            val session = userSessionDao.getSession()

            if (session == null) {
                Log.e("LIC_SAVE", "No se encontro la sesion")
                return false
            }

            if (licenseCatalog.isEmpty()) {
                fetchCatalog()
            }

            val selectedLicense = licenseCatalog.find {
                it.name == item.licenseTypes ||
                        it.code == item.licenseTypes
            }

            if (selectedLicense == null || selectedLicense.code.isBlank()) {
                Log.e("LIC_SAVE", "Tipo de licencia no encontrado")
                return false
            }

            val dto = item.toDto().copy(
                createdBy = session.userId,
                licenseTypes = listOf(selectedLicense.code)
            )

            Log.d("LIC_SAVE", "Codigo de licencia: ${selectedLicense.code}")

            val response = if (isNew) {
                api.create(dto)
            } else {
                api.update(item.recordId, dto)
            }

            Log.d("LIC_SAVE", "Codigo HTTP: ${response.code()}")

            if (!response.isSuccessful) {
                Log.e(
                    "LIC_SAVE",
                    "Error API: ${response.errorBody()?.string()}"
                )
                return false
            }

            val saved = response.body()?.data

            if (saved == null) {
                Log.e("LIC_SAVE", "La API no devolvio datos")
                return false
            }

            dao.upsert(saved.toEntity())

            Log.d("LIC_SAVE", "Registro guardado correctamente")

            return true

        } catch (e: Exception) {
            Log.e("LIC_SAVE", "Error al guardar", e)
            return false
        }
    }

    override suspend fun delete(id: String): Boolean {
        try {
            val response = api.delete(id)

            if (!response.isSuccessful) {
                println(response.errorBody()?.string())
                return false
            }

            dao.deleteById(id)

            return true

        } catch (e: Exception) {
            e.printStackTrace()
            return false
        }
    }
}