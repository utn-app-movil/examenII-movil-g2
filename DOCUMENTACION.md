
# Examen II - Programación para Dispositivos Móviles

## Módulo de inventario

El trabajo realizado consistió en identificar y corregir los errores presentes en el módulo de inventario, implementar correctamente las operaciones CRUD mediante la API REST y almacenar el catálogo de proveedores en Room.

Durante el desarrollo se respetaron las restricciones establecidas para los archivos compartidos y los demás módulos de la aplicación.

---

# 1. Errores identificados y soluciones aplicadas

## 1.1. Repositorio sin inicializar

**Archivo:** `InvViewModel.kt`

**Error:** El repositorio se encontraba declarado mediante `lateinit`, pero se utilizaba antes de ser inicializado, provocando el cierre de la aplicación al ingresar al módulo.

![Repositorio sin inicializar](img/Captura%20de%20pantalla%202026-12-12%20140028.png)

**Solución:** Se inicializó el repositorio antes de utilizar `itemsFlow`, proporcionando las dependencias necesarias para acceder a la API, los catálogos y la sesión del usuario.

---

## 1.2. Endpoints sin configurar

**Archivo:** `InvApiService.kt`

**Error:** Los métodos de la interfaz no tenían las anotaciones de Retrofit necesarias para realizar las solicitudes HTTP.

![Endpoints sin configurar](img/Captura%20de%20pantalla%202026-12-12%20140839.png)

**Solución:** Se agregaron las anotaciones `@GET`, `@POST`, `@PUT` y `@DELETE`, junto con `@Path` y `@Body` según la operación correspondiente. También se incorporó el endpoint para consultar un ingreso individual.

---

## 1.3. Acceso inseguro a la respuesta de la API

**Archivo:** `InvRepository.kt`

**Error:** El método `syncList()` utilizaba el operador `!!` para acceder al contenido de la respuesta, lo que representaba un riesgo ante valores nulos.

![Acceso inseguro a la respuesta](img/Captura%20de%20pantalla%202026-12-12%20141524.png)

**Solución:** Se obtuvo el contenido de la respuesta mediante operadores seguros y se comprobó que la solicitud fuera exitosa antes de utilizar los datos.

---

## 1.4. Identificador incorrecto al seleccionar un ingreso

**Archivo:** `InvListActivity.kt`

**Error:** Al seleccionar un ingreso del listado, se enviaba la cédula de la persona en lugar del identificador único del registro.

![Identificador incorrecto](img/Captura%20de%20pantalla%202026-12-12%20141649.png)

**Solución:** Se convirtió el objeto seleccionado a `InvModel` y se utilizó su atributo `recordId` para abrir el formulario de consulta y modificación.

---

## 1.5. Consulta individual desde la base de datos local

**Archivo:** `InvRepository.kt`

**Error:** El método `getById()` consultaba los ingresos desde Room en lugar de utilizar el endpoint correspondiente.

![Consulta individual local](img/Captura%20de%20pantalla%202026-12-12%20141757.png)

**Solución:** Se modificó el método para consultar directamente la API mediante el identificador único del ingreso.

---

## 1.6. DAO del catálogo sin implementar

**Archivo:** `InvCatalogDao.kt`

**Error:** La interfaz del catálogo de proveedores se encontraba vacía y no permitía almacenar ni consultar los proveedores en Room.

![DAO sin implementar](img/Captura%20de%20pantalla%202026-12-12%20142309.png)

**Solución:** Se implementaron los métodos `upsertAll()` y `getAll()` para insertar, actualizar y consultar los proveedores almacenados en la tabla `tbl_proveedores`.

---

## 1.7. Catálogo de proveedores sin almacenamiento local

**Archivo:** `InvRepository.kt`

**Error:** El método `fetchCatalog()` obtenía los proveedores desde la API, pero no los almacenaba en la base de datos local.

![Catálogo sin almacenamiento local](img/Captura%20de%20pantalla%202026-12-12%20142354.png)

**Solución:** Se modificó el método para convertir los proveedores recibidos en entidades `InvSupplierCatalogEntity` y almacenarlos mediante `InvCatalogDao`.

También se implementó el método `getLocalSuppliers()` para consultar los proveedores desde Room.

---

## 1.8. Proveedores definidos directamente en el código

**Archivo:** `InvCrudActivity.kt`

**Error:** El formulario contenía una lista de proveedores definidos manualmente en el código.

![Proveedores hardcodeados](img/Captura%20de%20pantalla%202026-12-12%20142746.png)

**Solución:** Se eliminaron los valores definidos manualmente y se utilizó una lista que se completa con los proveedores almacenados en Room.

---

## 1.9. Consulta incorrecta del catálogo desde el formulario

**Archivo:** `InvCrudActivity.kt`

**Error:** El formulario consultaba directamente la API para obtener los proveedores, en lugar de utilizar el catálogo almacenado en Room.

![Consulta incorrecta del catálogo](img/Captura%20de%20pantalla%202026-12-12%20142908.png)

**Solución:** Se modificó la carga del Spinner para utilizar el método `getLocalSuppliers()`. La descarga del catálogo se realiza al ingresar a `InvListActivity` y posteriormente se consulta desde la base de datos local.

---

## 1.10. Incompatibilidad de atributos con la API

**Archivos:** `InvEntity.kt` e `InvApiService.kt`

**Error:** El atributo `entryDateTime` no coincidía con el nombre `dateTime` solicitado por la API. Además, el teléfono se encontraba definido como un número entero, mientras que la API esperaba una cadena de texto.

![Atributos de la entidad](img/Captura%20de%20pantalla%202026-12-12%20144623.png)

![Cuerpo original de la solicitud](img/Captura%20de%20pantalla%202026-12-12%20144839.png)

**Solución:** Se agregó la anotación `@SerializedName("dateTime")` al atributo correspondiente. Para las operaciones POST y PUT se utilizó un `JsonObject`, convirtiendo el teléfono a texto antes de enviar la solicitud.

De esta manera se respetó la estructura requerida por la API sin modificar la clase protegida `Person`.

---

## 1.11. Confusión entre la cédula y el identificador del ingreso

**Archivo:** `InvEntity.kt`

**Error:** Durante la conversión de los modelos se utilizaba la cédula como valor alternativo de `recordId`. Ambos atributos representan información diferente y no deben sustituirse entre sí.

![Conversión incorrecta de identificadores](img/Captura%20de%20pantalla%202026-12-12%20144733.png)

**Solución:** Se corrigieron los métodos `toEntity()` y `toDomain()` para mantener separados ambos identificadores. La API es la encargada de generar el identificador único de cada ingreso.

---

## 1.12. Guardado exitoso aunque fallara la API

**Archivo:** `InvRepository.kt`

**Error:** El método `save()` retornaba `true` incluso cuando ocurría una excepción durante la comunicación con la API. Además, almacenaba el registro localmente aunque la solicitud hubiera fallado.

![Guardado incorrecto de ingresos](img/Captura%20de%20pantalla%202026-12-12%20145002.png)

**Solución:** Se modificó el método para comprobar que la respuesta HTTP fuera exitosa, que contuviera información y que el registro recibido tuviera un `recordId` válido. En caso contrario, retorna `false`.

También se incorporó el atributo `createdBy`, utilizando el identificador del usuario autenticado almacenado en la sesión, y se excluyó `recordId` del cuerpo JSON enviado.

---

## 1.13. Validaciones incompletas del formulario

**Archivo:** `InvCrudActivity.kt`

**Error:** El formulario solamente contemplaba algunas validaciones, permitiendo intentar guardar información incompleta o incorrecta.

![Validaciones iniciales](img/Captura%20de%20pantalla%202026-12-12%20145114.png)

![Validación de campos obligatorios](img/Captura%20de%20pantalla%202026-12-12%20152300.png)

**Solución:** Se incorporaron las siguientes validaciones antes de enviar la información a la API:

- Campos obligatorios completos.
- Cédula de entre 9 y 12 dígitos.
- Formato válido del correo electrónico.
- Teléfono numérico mayor a cero.
- Cantidad mayor a cero.
- Costo unitario mayor a cero y con un valor numérico finito.
- Selección de un proveedor.
- Fecha y hora interpretables y no superiores a la actual.

Cuando alguna de estas condiciones no se cumple, se muestra un mensaje y se evita realizar la solicitud.

---

## 1.14. Identificador faltante durante la modificación

**Archivo:** `InvCrudActivity.kt`

**Error:** Al construir el modelo dentro de `doSave()`, no se incluía el identificador único del ingreso que se estaba modificando.

![Modelo sin identificador del ingreso](img/Captura%20de%20pantalla%202026-12-12%20150854.png)

**Solución:** Se incorporó el atributo `recordId`, utilizando el valor de `currentId`. Esto permite realizar la solicitud PUT sobre el ingreso correspondiente.

---

## 1.15. Identificador incorrecto durante la eliminación

**Archivo:** `InvCrudActivity.kt`

**Error:** El método `doDelete()` utilizaba la cédula ingresada en el formulario para realizar la eliminación.

![Identificador incorrecto al eliminar](img/Captura%20de%20pantalla%202026-12-12%20151436.png)

**Solución:** Se sustituyó la cédula por el valor de `currentId`, que contiene el identificador único del ingreso seleccionado.

---

## 1.16. Eliminación exitosa aunque fallara la solicitud

**Archivo:** `InvRepository.kt`

**Error:** El método `delete()` retornaba `true` independientemente del resultado de la solicitud DELETE. También eliminaba la información local aunque la operación remota hubiera fallado.

![Método de eliminación incorrecto](img/Captura%20de%20pantalla%202026-12-12%20151520.png)

**Solución:** Se modificó el método para retornar `true` únicamente cuando la respuesta HTTP sea exitosa. Si ocurre un error, retorna `false`.

---

## 1.17. Consultas SQL con identificadores incorrectos

**Archivo:** `InvDao.kt`

**Error:** Las consultas de búsqueda y eliminación utilizaban tanto `recordId` como `id`, lo que podía ocasionar confusiones entre el identificador del ingreso y la cédula.

![Consulta de eliminación incorrecta](img/Captura%20de%20pantalla%202026-12-12%20151617.png)

![Consulta individual incorrecta](img/Captura%20de%20pantalla%202026-12-12%20151647.png)

**Solución:** Se corrigieron ambas consultas para utilizar únicamente `recordId`.

Posteriormente, estas consultas dejaron de utilizarse en las operaciones CRUD, debido a que los ingresos se consultan y administran directamente mediante la API.

---

## 1.18. Almacenamiento de ingresos en Room

**Archivo:** `InvRepository.kt`

**Error:** El listado obtenía los ingresos desde Room y el método `syncList()` almacenaba los registros recibidos desde la API en la base de datos local.

![Origen local de los ingresos](img/Captura%20de%20pantalla%202026-12-12%20154406.png)

![Almacenamiento local de ingresos](img/Captura%20de%20pantalla%202026-12-12%20154439.png)

**Solución:** Se implementó `MutableStateFlow` para mantener temporalmente en memoria los ingresos obtenidos directamente desde la API.

Cada consulta exitosa reemplaza el listado completo, evitando conservar registros eliminados remotamente.

También se eliminaron las operaciones de almacenamiento local de los métodos de consulta, guardado y eliminación. Room continúa utilizándose para la sesión del usuario y el catálogo de proveedores.

---

## 1.19. Error de compilación por modificación del constructor

**Archivos:** `InvRepository.kt` e `InvViewModel.kt`

**Error:** Durante la eliminación de las operaciones locales de inventario, se retiró el parámetro `InvDao` del constructor del repositorio. Esto provocó errores de compilación en `RepositoryFactory.kt`, debido a que esta clase utilizaba la estructura original del constructor.

![Error de compilación](img/Captura%20de%20pantalla%202026-12-12%20154931.png)

**Solución:** Se restauró el parámetro `InvDao` en el constructor y su correspondiente argumento en `InvViewModel`.

Se conservó la compatibilidad con `RepositoryFactory` sin modificar dicho archivo y sin volver a utilizar Room para las operaciones CRUD de inventario.

---

## 1.20. Teléfono inválido convertido en cero

**Archivo:** `InvCrudActivity.kt`

**Error:** Cuando el número telefónico estaba vacío o no podía convertirse a un número entero, se asignaba automáticamente el valor cero.

**Solución:** Se eliminó el valor alternativo y se agregó una validación para impedir que se realice la solicitud cuando el teléfono sea nulo o menor o igual a cero.

---


# 5. Pruebas de funcionamiento de la aplicación

## 5.1. Listado de inventario

Al ingresar al módulo se consultan los ingresos directamente desde la API REST y se muestran los registros disponibles en el listado.

<img src="img/Captura%20de%20pantalla%202026-12-12%20161455.png" width="300">

---

## 5.2. Búsqueda de ingresos

El buscador permite filtrar los registros por el nombre de la persona, código del producto, nombre del producto o proveedor.

<img src="img/Captura%20de%20pantalla%202026-12-12%20161515.png" width="300">

---

## 5.3. Registro de un ingreso

Se completó el formulario con los datos de la persona encargada, la información del producto, la cantidad, el proveedor, el costo unitario y la fecha de ingreso.

<img src="img/Captura%20de%20pantalla%202026-12-12%20161659.png" width="300">

Una vez guardada la información, se consultó nuevamente el ingreso para comprobar que los datos fueron registrados correctamente.

<img src="img/Captura%20de%20pantalla%202026-12-12%20161714.png" width="300">

---

## 5.4. Modificación de un ingreso

Se seleccionó un ingreso existente y se modificaron algunos de sus datos, entre ellos el teléfono, la cantidad y el costo unitario del producto.

<img src="img/Captura%20de%20pantalla%202026-12-12%20161801.png" width="300">

Posteriormente, se consultó nuevamente el ingreso para comprobar que los cambios realizados se conservaron correctamente.

<img src="img/Captura%20de%20pantalla%202026-12-12%20161813.png" width="300">

---

## 5.5. Eliminación de un ingreso

Al seleccionar la opción de eliminar, la aplicación presenta un diálogo de confirmación antes de ejecutar la operación.

<img src="img/Captura%20de%20pantalla%202026-12-12%20161947.png" width="300">

Después de confirmar la eliminación, se regresa al listado y se comprueba que el ingreso eliminado ya no aparece.

<img src="img/Captura%20de%20pantalla%202026-12-12%20161956.png" width="300">

---

# 6. Evidencias técnicas de funcionamiento

## 6.1. Almacenamiento del catálogo en Room

Mediante Database Inspector se comprobó que los proveedores obtenidos desde la API se almacenaron correctamente en la tabla `tbl_proveedores`.

![Catálogo de proveedores en Room](img/Captura%20de%20pantalla%202026-12-12%20143802.png)

Esta información se utiliza para completar el Spinner del formulario de inventario.

---

## 6.2. Comunicación con la API REST

Mediante Network Inspector se verificaron las solicitudes realizadas desde la aplicación hacia el servidor.

En la siguiente captura se observan las solicitudes relacionadas con la autenticación, la descarga del catálogo, la consulta del inventario y el registro de un ingreso. Se obtuvieron respuestas HTTP 200 y 201.

![Comunicación con la API](img/Captura%20de%20pantalla%202026-12-12%20150642.png)

---

## 6.3. Consulta individual de ingresos

Se comprobó la comunicación con los endpoints correspondientes a los ingresos individuales mediante sus identificadores únicos.

![Solicitudes de inventario](img/Captura%20de%20pantalla%202026-12-12%20151156.png)

En la siguiente evidencia se observa una solicitud GET con respuesta HTTP 200 y la información del ingreso seleccionado en formato JSON.

![Consulta individual mediante GET](img/Captura%20de%20pantalla%202026-12-12%20151321.png)

---

## 6.4. Comprobación de los datos modificados

Después de modificar un ingreso, se realizó nuevamente una consulta GET para comprobar los datos almacenados en el servidor.

La respuesta contiene el identificador del ingreso, los datos personales, la información del producto, la cantidad, el costo unitario y los atributos de auditoría.

![Comprobación de datos modificados](img/Captura%20de%20pantalla%202026-12-12%20162010.png)

---

## 6.5. Eliminación mediante la API

Se comprobó mediante Network Inspector que la eliminación se realiza utilizando el método DELETE y el identificador único del ingreso.

La solicitud obtuvo una respuesta HTTP 200, confirmando que el servidor procesó correctamente la eliminación.

![Primera prueba de eliminación](img/Captura%20de%20pantalla%202026-12-12%20152010.png)

Se realizó una segunda prueba de eliminación durante las comprobaciones finales del módulo.

![Prueba final de eliminación](img/Captura%20de%20pantalla%202026-12-12%20162016.png)

---

# 7. Resultado final

Se corrigieron los errores identificados en el módulo de inventario y se implementaron las operaciones de registro, consulta, modificación y eliminación mediante la API REST.

El catálogo de proveedores se descarga desde el servidor y se almacena en Room, mientras que los ingresos se administran directamente mediante los endpoints correspondientes.

Las pruebas realizadas permitieron comprobar el funcionamiento general del módulo, la persistencia local del catálogo y la comunicación con el servidor, respetando las restricciones establecidas para los archivos protegidos del proyecto.
