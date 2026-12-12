1. Este es el error 01:
Al iniciar sesión correctamente e ingresar al módulo Events, la aplicación se cae.
![Error 01](Errores/Error01.png)
Se dio por esto:
La variable repository de EveViewModel está siendo
utilizada antes de inicializarse, provocando una
excepción UninitializedPropertyAccessException.
Solución:
Se inicializó el repositorio de EveViewModel mediante
el método getEveRepository() de RepositoryFactory,
para que esté disponible antes de ser utilizado
por itemsFlow.

2. Este es el error 02:
Al ejecutar la aplicación e ingresar al módulo Events y registrar un nuevo asistente la aplicación mostró un mensaje de almacenamiento exitoso.
pero al revisar no aparecían las solicitudes GET ni POST correspondientes al módulo Events aunque las solicitudes de inicio de sesión y del catálogo territorial funcionaban correctamente.
![Error 02](Errores/Error02.png)
Se dio por esto:
Los métodos de EveApiService no tenían las anotaciones
HTTP requeridas por Retrofit para realizar las solicitudes
al servidor.
Esta es la solución:
Se agregaron las anotaciones @GET, @POST, @PUT,
@DELETE, @Body y @Path a los métodos correspondientes.

3. Este es el error 03:

Al intentar registrar una inscripción, la API devolvía un error VALIDATION_ERROR, impidiendo almacenar la información en el servidor.

Se dio por esto:

La estructura de los datos enviados no coincidía con la esperada por la API:
- El teléfono se enviaba como Int y la API esperaba un String.
- Se enviaba seatNumber en lugar de seatNum.
- Se enviaba eventDateTime en lugar de dateTime.
- El atributo createdBy se enviaba vacío.
Esta es la solución:

Se modificó el tipo de dato del teléfono en EveEntity.kt:
val phone: String = ""
Se realizaron las conversiones correspondientes entre la entidad y el modelo:
phone = phone.toIntOrNull() ?: 0
phone = phone.toString()
También se utilizaron las anotaciones de Gson para establecer los nombres esperados por la API:
@SerializedName("seatNum")
val seatNumber: String = ""
@SerializedName("dateTime")
val eventDateTime: String = ""
Finalmente, se recuperó el identificador del usuario autenticado desde Room y se incorporó al registro antes de enviarlo.
val userId = userSessionDao.getSession()?.userId
if (userId.isNullOrBlank()) return false

val itemWithUser = item.copy(createdBy = userId)

4. Este es el error 04:

Al ingresar al formulario de inscripción, el Spinner correspondiente al tipo de evento mostraba nombres de sedes en lugar de tipos de eventos.

Se dio por esto:

El método fetchCatalog() recuperaba los nombres de las sedes y estos se utilizaban incorrectamente para reemplazar los valores de eventTypes.

Esta es la solución:

Se eliminó el bloque de código que reemplazaba los tipos de eventos con las sedes obtenidas desde la API.
lifecycleScope.launch {
    val fetched = viewModel.fetchCatalog()
    if (fetched.isNotEmpty()) {
        eventTypes.clear()
        eventTypes.addAll(fetched)
        updateSpinner()
    }
}
De esta manera, el Spinner volvió a mostrar los tipos de eventos originales.

5. Este es el error:

Al intentar guardar una inscripción con información incorrecta, la API devolvía un error, pero la aplicación mostraba un mensaje indicando que la información se había guardado correctamente.

Se dio por esto:

El método save() de EveRepository.kt almacenaba la información en Room y retornaba true independientemente del resultado de la solicitud HTTP.

Incluso cuando ocurría una excepción, se retornaba un resultado exitoso.

Esta es la solución:
Se eliminaron las operaciones de almacenamiento local y se utilizó el resultado de la solicitud HTTP.
return res.isSuccessful

6. Este es el error:

Al intentar actualizar una inscripción existente, la API devolvía el siguiente mensaje:
{
    "data": null,
    "responseCode": "RECORD_NOT_FOUND",
    "message": "No se encontró la inscripción con recordId '999999983'."
}
Se dio por esto:
Se estaba utilizando la identificación del asistente (id) en lugar del identificador único del registro (recordId) generado por la API.

Esta es la solución:

Se agregó una variable en EveCrudActivity.kt para conservar el identificador original.
private var currentRecordId: String = ""
Al cargar la información del registro, se recuperó dicho identificador:
currentRecordId = item.recordId


Posteriormente, se incorporó al modelo al guardar:
val model = EveModel(
    recordId = currentRecordId,
    id = id,
)
Después de realizar los cambios, la API devolvió RECORD_UPDATED, confirmando que la actualización se realizó correctamente.

7. Este es el error:

Durante la revisión del código se identificó que la eliminación utilizaba la identificación del asistente y retornaba un resultado exitoso independientemente de la respuesta de la API.

Se dio por esto:

El método doDelete() recuperaba el valor de txtId, mientras que el repositorio eliminaba la información localmente y retornaba true incluso cuando ocurría una excepción.

Esta es la solución:

Se modificó el identificador utilizado para eliminar:
val id = currentRecordId


También se corrigió el método delete() del repositorio:
override suspend fun delete(id: String): Boolean {
    return try {
        api.delete(id).isSuccessful
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

8. El listado utilizaba registros almacenados localmente
Este es el error:

El listado de inscripciones dependía de la información almacenada en Room, en lugar de consultar directamente los registros de la API REST, como solicitaba el profesor.

Esto podía generar inconsistencias entre los registros locales y los existentes en el servidor.

Se dio por esto:

El método getAllFlow() recuperaba la información desde el DAO y syncList() almacenaba los registros recibidos desde la API en Room.

Esta es la solución:

Se implementó un MutableStateFlow para mantener temporalmente los registros obtenidos desde la API.
private val items =
    MutableStateFlow<List<EveEntity>>(emptyList())


Se modificó el método que proporciona los registros:
override fun getAllFlow(): Flow<List<EveEntity>> = items


También se modificó syncList():
if (response.isSuccessful && response.body()?.data != null) {
    items.value = response.body()!!.data!!
}
Finalmente, se modificó getById() para consultar los registros desde la API.

9. Este es el error:

Durante la revisión del repositorio se identificó que las sedes obtenidas desde la API no se almacenaban en la base de datos local.

Se dio por esto:

La interfaz EveCatalogDao.kt estaba vacía y el método fetchCatalog() únicamente recuperaba los nombres de las sedes.

Esta es la solución:

Se agregaron los métodos necesarios para insertar, actualizar y consultar las sedes.
@Upsert
suspend fun upsertVenues(venues: List<EveVenueCatalogEntity>)

@Query("SELECT * FROM tbl_sedes_eventos ORDER BY name")
suspend fun getVenues(): List<EveVenueCatalogEntity>


Posteriormente, se modificó fetchCatalog() para convertir los datos recibidos desde la API en entidades de Room y almacenarlos mediante upsertVenues().