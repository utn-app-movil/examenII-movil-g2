# Examen II – Servicio de Notificaciones (Android)

**Estudiante:** Gerson Sosa

Este documento resume los errores que encontré en el proyecto, cómo los corregí y una demostración final de la aplicación funcionando.

---

## Tabla de contenido

1. [Errores encontrados](#errores-encontrados)
2. [Correcciones de los errores 3, 4, 5, 6 y 7](#correcciones-de-los-errores-3-4-5-6-y-7)
3. [Qué hace la solución, error por error](#qué-hace-la-solución-error-por-error)
4. [Errores 8, 9 y 10](#errores-8-9-y-10)
5. [Corrección de los errores 8, 9 y 10](#corrección-de-los-errores-8-9-y-10)
6. [Demostración](#demostración)

---

## Errores encontrados

### Error 1: `repository` es `lateinit` y nadie lo asigna

En `NotifViewModel`, la línea 14 da error porque `repository` está declarado como `lateinit` y en ningún lugar se le asigna un valor, por lo que la app falla al intentar usarlo.

![Error 1: repository declarado como lateinit](images/image1.png)

**Solución:** se declara como `private val repository = ...`, ya que el repositorio existe desde el momento en que se crea el ViewModel y no hace falta inicializarlo después.

![Solución 1: repository como private val](images/image2.png)

---

### Error 2: `NotifApiService` sin anotaciones HTTP

En `NotifApiService` faltan las anotaciones `@GET`, `@POST`, `@PUT` y `@DELETE`. Sin ellas, Retrofit no sabe qué método HTTP ni qué URL usar en cada función.

![Error 2: NotifApiService sin anotaciones](images/image3.png)

**Solución:** se agregan las anotaciones correspondientes a cada función. Con ellas Retrofit sabe qué petición HTTP armar (GET, POST, PUT o DELETE) y a qué dirección enviarla; sin ellas no podía distinguir si era un GET o un POST ni a qué endpoint ir.

![Solución 2: NotifApiService con @GET, @POST, @PUT y @DELETE](images/image4.png)

---

### Error 3: el CRUD no va directamente al API

En `NotifRepository`, el `save` captura la excepción cuando el API falla y guarda el registro en Room, devolviendo `true` aunque nunca se envió nada al servidor. La app le dice al usuario que todo salió bien cuando no es cierto.

![Error 3: save guarda en Room y devuelve true si el API falla](images/image5.png)

En `delete` (línea 43) pasa algo parecido: el borrado se ejecuta siempre y devuelve `true`, así que el registro desaparece de Room aunque el servidor no lo haya borrado.

![Error 3: delete devuelve true siempre y borra en Room](images/image6.png)

---

### Error 4: el catálogo no se guarda en Room

`NotifCatalogDao` está vacío, por lo que no hay forma de guardar ni de leer el catálogo de prioridades en Room.

![Error 4: NotifCatalogDao vacío](images/image7.png)

Además, `fetchCatalog` en `NotifRepository` solo devuelve los nombres y no guarda nada de lo que trae el API.

![Error 4: fetchCatalog solo devuelve nombres](images/image8.png)

---

### Error 5: la lista sale de Room y no del API

En `NotifRepository`, la lista se obtiene desde Room. Según las instrucciones, la lista debe funcionar directamente con `GET /api/notifications`, y Room solo debe usarse para la sesión y los catálogos.

![Error 5: la lista se lee de Room en lugar del API](images/image9.png)

---

### Error 6: `createdBy` nunca se envía

`NotifRepository` recibe `userSessionDao` pero nunca lo usa, por lo que el campo `createdBy` no se manda al servidor. Según el README del examen, se tiene que enviar el usuario logueado en cada `POST` y `PUT`.

![Error 6: userSessionDao recibido pero sin usar](images/image10.png)

---

### Error 7: `PUT` y `DELETE` usan la cédula en lugar del `recordId`

En `NotifEntity`, el método `toEntity()` asigna `recordId = id` cuando `recordId` viene vacío. Por eso las operaciones `PUT` y `DELETE` terminan usando la cédula como identificador, en lugar del `recordId` que realmente asigna el servidor.

![Error 7: toEntity() usa id como recordId cuando está vacío](images/image11.png)

---

## Correcciones de los errores 3, 4, 5, 6 y 7

### DAO del catálogo

Se completó `NotifCatalogDao` con dos funciones: `getAll()`, que lee todas las prioridades de la tabla `tbl_prioridades`, y `upsertAll()`, que inserta o actualiza la lista de prioridades. Con esto el catálogo ya se puede guardar y consultar en Room.

![DAO del catálogo con getAll y upsertAll](images/image12.png)

### Repositorio

Cambios principales en `NotifRepository`:

- **Lista (`syncList` y `items`):** se agrega un `MutableStateFlow` llamado `items`. La función `syncList()` pide la lista al API con `api.getAll()` y actualiza ese flujo; `getAllFlow()` expone ese flujo a la pantalla.
- **Búsqueda (`findByKey`):** sincroniza la lista y busca un registro por `id` o por `recordId`, para no depender solo de la cédula.
- **Catálogo (`fetchCatalog`):** pide el catálogo al API, lo guarda en Room con `upsertAll()` y devuelve los nombres leyendo desde el DAO. Si el API falla, igual se devuelve lo que ya estaba guardado.

![Repositorio: items, findByKey, fetchCatalog y syncList](images/image13.png)

- **Guardar (`save`):** primero valida si el registro es nuevo o existente (devuelve `false` si ya existe la cédula al crear, o si no existe al actualizar). Luego obtiene el usuario de la sesión con `userSessionDao` y lo envía en `createdBy`, y usa `recordId` para el `PUT`. Devuelve `response.isSuccessful`, y si hay excepción devuelve `false` en lugar de guardar en Room.
- **Eliminar (`delete`):** busca el registro y llama al API con su `recordId`. Solo devuelve `true` si el servidor realmente lo borró.

![Repositorio: save y delete directos al API](images/image14.png)

---

## Qué hace la solución, error por error

- **Error 3:** `save` y `delete` ahora van directamente al API. Ya no existe el `catch` que guardaba en Room y devolvía `true`; si el servidor falla, la función devuelve `false` y la pantalla puede avisar del problema.
- **Error 4:** el catálogo ahora se guarda en Room mediante `NotifCatalogDao`. `fetchCatalog` trae las prioridades del API, las guarda y devuelve los nombres desde la base de datos.
- **Error 5:** la lista ahora se obtiene del API con `GET /api/notifications` a través de `syncList()`. Room queda solo para la sesión y el catálogo, como piden las instrucciones.
- **Error 6:** `save` lee el usuario logueado desde `userSessionDao` y lo manda en `createdBy` en cada `POST` y `PUT`.
- **Error 7:** `PUT` y `DELETE` usan el `recordId` del servidor (con `findByKey` se encuentra el registro por cédula o por `recordId`), en lugar de la cédula.

---

## Errores 8, 9 y 10

### Error 8: valores fijos al guardar en `NotifCrudActivity`

Al guardar, el modelo se construía con valores escritos a mano (`channel = "EMAIL"`, `priority = "ALTA"` y `read = false`), así que sin importar lo que el usuario eligiera siempre se enviaban esos mismos datos.

![Error 8: valores fijos en NotifCrudActivity](images/image15.png)

### Error 9: el layout no cumple el README

La pantalla estaba hecha como un formulario de correo (campos CC, CCO, destinatarios con checkboxes y fecha de envío), cuando el README pide un formulario de notificaciones con prioridad y estado de lectura.

![Error 9: layout original que no cumple el README](images/image16.png)

### Error 10: validaciones casi inexistentes

En `NotifCrudActivity` solo se revisaba que el id, el título y el mensaje no estuvieran vacíos. Esto permitía guardar una cédula con letras, un teléfono de 3 dígitos o un correo sin `@`.

![Error 10: validaciones mínimas en NotifCrudActivity](images/image17.png)

---

## Corrección de los errores 8, 9 y 10

### `NotifValidator`

Se creó el objeto `NotifValidator`, que concentra todas las validaciones del formulario en un solo lugar. Define constantes para las reglas (teléfono de 8 dígitos, cédula de 9 a 12 dígitos) y los mensajes de error. La función `validate()` revisa en orden: que los campos obligatorios no estén vacíos, que la cédula tenga solo números y la longitud correcta, que el teléfono tenga 8 dígitos, que el correo sea válido (usando `Patterns.EMAIL_ADDRESS`) y que se haya seleccionado una prioridad. Devuelve el mensaje de error correspondiente, o `null` si todo está correcto.

![NotifValidator con las reglas y mensajes de validación](images/image18.png)

### `NotifViewModel`

Se agregó la función `existsDuplicate()`. Esta sincroniza la lista con el API y revisa si ya existe una notificación con la misma cédula, para evitar duplicados al crear un registro nuevo.

![Función existsDuplicate en NotifViewModel](images/image19.png)

### Layout

Se rediseñó el layout para que coincida con el README: campos de cédula/ID, nombre, apellidos, teléfono, correo, dirección, título y mensaje, además de un `Spinner` para elegir la prioridad y un `CheckBox` "Leída". Los campos de cédula y teléfono usan teclado numérico, y el de correo usa el tipo `textEmailAddress`.

![Nuevo layout con Spinner de prioridad y CheckBox Leída](images/image20.png)

### `NotifCrudActivity`

Cambios realizados en la actividad:

- `loadPriorities()` obtiene el catálogo desde el API (guardándolo en Room) y llena el `Spinner` de prioridades. Si no se puede cargar, muestra el mensaje `MSG_CATALOG`.
- `loadExistingData()` carga los datos de un registro existente cuando se edita, incluyendo la prioridad seleccionada y el estado de leída.

![NotifCrudActivity: carga de prioridades y datos existentes](images/image21.png)

- `buildModel()` ahora arma el modelo con lo que el usuario escribió en cada campo (con `trim()`), tomando la prioridad del `Spinner` y el estado de lectura del `CheckBox`, en lugar de los valores fijos.
- `doSave()` valida primero con `NotifValidator`; si hay error lo muestra en un `Toast` y no continúa. Si es un registro nuevo, también revisa con `existsDuplicate()` que la cédula no exista antes de llamar a `save`.

![NotifCrudActivity: buildModel y doSave con validaciones](images/image22.png)

---

## Demostración

Pantalla principal de la aplicación funcionando: muestra el título "Email Service", el botón **Add New**, el buscador y la lista de notificaciones traída desde el API (en este caso, la notificación "[Alta] Mantenimiento Programado - Admin Sistemas").

![Demostración de la aplicación funcionando](images/image23.png)
