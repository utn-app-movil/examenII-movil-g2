
# Documentacion de errores - Training

**Estudiante:** Siany Noemi Solis Barboza  
**Escenario 18:** Capacitacion  
**Rama:** siany  
**Prefijo:** train_

## 1. Cierre inesperado de la aplicacion

**Problema:** Al ingresar al modulo Training, la aplicacion se cerraba porque el repositorio no estaba inicializado.

**Por que es un problema:** Impide ingresar al modulo y utilizar cualquiera de sus funcionalidades.

**Solucion aplicada:** Se utilizo Logcat y un breakpoint para identificar el error. Se inicializo TrainRepository dentro de TrainViewModel con las dependencias necesarias.

### Evidencias

![Cierre de la aplicacion](evidence/img-1.png)

![Error en Logcat](evidence/img-2.png)

![Causa del error](evidence/img-3.png)

![Uso del breakpoint](evidence/img-4.png)

## 2. Falta de anotaciones HTTP

**Problema:** Los metodos de TrainApiService no tenian las anotaciones necesarias para realizar peticiones HTTP.

**Por que es un problema:** Retrofit no reconoce que tipo de peticion debe realizar, lo que impide la comunicacion con la API.

**Solucion aplicada:** Se agregaron las anotaciones GET, POST, PUT, DELETE, Body y Path segun cada operacion.

### Evidencias

![Depuracion del repositorio](evidence/img-5.png)

![Error de Retrofit](evidence/img-6.png)

![Correccion del servicio](evidence/img-7.png)

## 3. Identificador incorrecto

**Problema:** Se utilizaba la cedula del participante para actualizar una capacitacion, provocando un error 404 Not Found.

**Por que es un problema:** Una persona puede estar inscrita en varios cursos. La cedula no permite identificar una capacitacion especifica.

**Solucion aplicada:** Se utilizo recordId como identificador de cada capacitacion para realizar las operaciones correspondientes.

### Evidencias

![Error 404](evidence/img-8.png)

![Peticiones realizadas](evidence/img-9.png)

## 4. Datos incorrectos enviados a la API

**Problema:** El telefono se enviaba como numero y no se enviaba correctamente el campo createdBy. La API devolvia un error 400 Bad Request.

**Por que es un problema:** Los datos enviados no coinciden con los tipos y campos requeridos por la API, por lo que el registro es rechazado.

**Solucion aplicada:** Se convirtio el telefono a String y se obtuvo el identificador del usuario desde la sesion almacenada en Room. Se utilizaron breakpoints para revisar los valores antes de enviar la peticion.

### Evidencias

![Error 400](evidence/img-10.png)

![Inspeccion de variables](evidence/img-11.png)

## 5. Error en el tipo de dato Map

**Problema:** Retrofit generaba una excepcion al recibir el Map utilizado para enviar los datos.

**Por que es un problema:** La peticion no logra construirse correctamente y los datos no llegan a la API.

**Solucion aplicada:** Se agrego JvmSuppressWildcards al tipo de dato Map en los metodos de creacion y actualizacion.

### Evidencia

![Error del Map](evidence/img-12.png)

## 6. Cursos hardcodeados

**Problema:** Los nombres de los cursos estaban escritos directamente en el codigo.

Los valores originales eran:

- Kotlin
- Android Studio
- Git
- Scrum
- Curso General

**Por que es un problema:** Los nombres no coincidian con el catalogo de la API. Ademas, si los cursos cambian, seria necesario modificar el codigo de la aplicacion.

**Solucion aplicada:** Se descargaron los catalogos desde la API y se almacenaron en las tablas tbl_cursos y tbl_nota_minima de Room. Los CheckBox se generan dinamicamente con los cursos almacenados.

### Evidencia

![Cursos dinamicos](evidence/img-13.png)

## 7. Error al seleccionar varios cursos

**Problema:** Al seleccionar varios cursos, sus nombres se enviaban juntos en un solo campo courseName.

**Por que es un problema:** La API interpreta los nombres concatenados como un unico curso inexistente y devuelve COURSE_NOT_FOUND.

**Solucion aplicada:** Se realiza una peticion POST por cada curso seleccionado, permitiendo registrar varias capacitaciones para una misma persona.

### Evidencias

![Error de multiseleccion](evidence/img-14.png)

![Cursos registrados correctamente](evidence/img-15.png)

## 8. Fecha de capacitacion no recuperada

**Problema:** La fecha de capacitacion aparece vacia al consultar o editar un registro.

**Por que es un problema:** El usuario no puede visualizar la fecha que ingreso anteriormente y debe introducirla nuevamente al editar.

**Solucion aplicada:** Se verifico mediante Logcat que la aplicacion envia completionDate, pero la API no devuelve este atributo. Se implemento la validacion del formato y se impide seleccionar fechas anteriores al dia actual.

**Observacion:** La recuperacion de la fecha queda pendiente de una correccion en la API. No se utilizo createdAt como reemplazo porque representa la fecha de creacion del registro.

### Evidencia

![Respuesta de la API](evidence/img-16.png)

## 9. Formulario vacio al editar

**Problema:** Al seleccionar una capacitacion existente, el formulario aparecia vacio.

**Por que es un problema:** Impide consultar y editar los datos registrados anteriormente.

**Solucion aplicada:** Se modifico TrainListActivity para enviar recordId al formulario. El repositorio consulta la API y recupera la capacitacion correspondiente.

### Antes

![Formulario vacio](evidence/img-17.png)

### Despues

![Formulario corregido](evidence/img-18.png)

## 10. Validacion de cursos duplicados

**Problema:** La aplicacion permitia intentar registrar nuevamente cursos que el participante ya habia aprobado.

**Por que es un problema:** Genera peticiones innecesarias y permite intentar registrar informacion que incumple las reglas del sistema.

**Solucion aplicada:** Antes de guardar, se consultan los registros de la API y se compara la nota obtenida con la nota minima almacenada en Room.

Si el participante ya aprobo el curso, se muestra un mensaje y se impide el registro. Si lo reprobo, puede volver a realizarlo.

### Evidencia

![Validacion de duplicados](evidence/img-19.png)

## 11. Valores hardcodeados en el formulario

**Problema:** El codigo original asignaba automaticamente los siguientes valores:

- Instructor: Prof. Juan Perez.
- Horas: 40.
- Nota: 85.
- Estado: APROBADO.

**Por que es un problema:** Todos los participantes recibian los mismos valores, aunque pertenecieran a cursos diferentes. Esto genera informacion incorrecta y dificulta el mantenimiento del sistema.

**Solucion aplicada:**

- El instructor se ingresa desde el formulario.
- La nota se ingresa desde el formulario.
- Las horas se obtienen del catalogo de Room.
- El estado se calcula comparando la nota con la nota minima.
- El usuario responsable se obtiene de la sesion.

### Evidencia

![Formulario actualizado](evidence/img-20.png)

## 12. Informacion recortada en el listado

**Problema:** El diseño del listado original tenia un espacio limitado para mostrar la informacion.

**Por que es un problema:** No permitia visualizar correctamente el instructor, las horas, la nota y el estado del participante.

**Solucion aplicada:** Se creo TrainListAdapter y el archivo train_item_list.xml para mostrar la informacion completa sin modificar el adaptador utilizado por los otros modulos.

### Antes

![Listado original](evidence/img-21.png)

### Despues

![Listado corregido](evidence/img-22.png)

## 13. Almacenamiento incorrecto de capacitaciones

**Problema:** El repositorio original almacenaba los registros de capacitaciones en Room.

**Por que es un problema:** El examen solicita que las operaciones CRUD se realicen directamente contra la API REST. El almacenamiento local puede mostrar informacion desactualizada.

**Solucion aplicada:** Se modifico TrainRepository para consultar, crear, actualizar y eliminar directamente mediante la API.

Se utiliza MutableStateFlow para mantener temporalmente los registros en memoria. Room se utiliza para los catalogos y la sesion del usuario.

## 14. Confirmacion incorrecta del guardado

**Problema:** El repositorio podia indicar que un registro fue guardado aunque la peticion a la API fallara.

**Por que es un problema:** El usuario recibe una confirmacion incorrecta y puede pensar que sus datos fueron almacenados.

**Solucion aplicada:** Se verifica isSuccessful antes de confirmar las operaciones. Si la API devuelve un error, el repositorio retorna false y la aplicacion muestra un mensaje de error.

## 15. Otras malas practicas identificadas

### Textos hardcodeados

**Problema:** Existen textos escritos directamente en archivos XML y Kotlin.

**Por que es un problema:** Dificulta el mantenimiento y la traduccion de la aplicacion.

**Solucion propuesta:** Utilizar recursos String. No se modifico strings.xml debido a las restricciones del examen.

### Colores hardcodeados

**Problema:** Algunos colores se encuentran definidos directamente en el codigo y los layouts.

**Por que es un problema:** Dificulta realizar cambios generales en el diseño.

**Solucion propuesta:** Utilizar recursos de colores para centralizar los valores.

### Informacion sensible en Logcat

**Problema:** Los registros HTTP muestran datos de autenticacion, incluyendo contraseñas y tokens.

**Por que es un problema:** Una persona con acceso a estos registros podria obtener informacion confidencial.

**Solucion propuesta:** Evitar registrar credenciales y tokens, y limitar los registros HTTP en produccion. No se modifico ApiClient debido a las restricciones del examen.

## 16. Requisitos cumplidos

- [x] Correccion de errores del modulo.
- [x] Uso de breakpoints.
- [x] Inspeccion de variables.
- [x] Identificacion de errores mediante Logcat.
- [x] Creacion de capacitaciones.
- [x] Consulta de capacitaciones.
- [x] Actualizacion de capacitaciones.
- [x] Eliminacion de capacitaciones.
- [x] CRUD directamente contra la API REST.
- [x] Catalogos almacenados en Room.
- [x] Seleccion dinamica de cursos.
- [x] Multiseleccion de cursos.
- [x] Validacion de fechas.
- [x] Validacion de cursos previamente aprobados.
- [x] Correccion de datos funcionales hardcodeados.
- [x] Documentacion de errores y malas practicas.
- [x] Evidencias del proceso de depuracion.
- [ ] Recuperacion de la fecha desde la API.

## 17. Observaciones finales

Se realizaron pruebas de creacion, consulta, actualizacion, eliminacion, multiseleccion y validacion de duplicados.

El PDF solicita registrar una fecha futura de capacitacion, mientras que el README contempla tambien el registro de calificaciones. Se incorporaron los campos de ambos documentos.

La API no devuelve la fecha de capacitacion, por lo que esta limitacion queda documentada.

La multiseleccion se realiza mediante peticiones individuales. Si una peticion falla, existe la posibilidad de que algunos cursos se hayan registrado y otros no.

Las correcciones se realizaron dentro del modulo Training, respetando las restricciones establecidas para los archivos compartidos.
