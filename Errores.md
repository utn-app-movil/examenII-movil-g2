### Error 1: Repositorio sin inicializar en PayenViewModel

Al ingresar al módulo Payment Ensurance, la aplicación se cerraba inesperadamente debido a que se intentaba utilizar el repositorio de `PayenViewModel.kt` sin haberlo inicializado.

Mediante el debugger se identificó la excepción `UninitializedPropertyAccessException`, la cual indica que la propiedad `repository` no ha sido inicializada.

![](imgEvidencia/error1.png)

**Solución:** Se inicializó la propiedad `repository` mediante el método `getPayenRepository()` de `RepositoryFactory` antes de utilizarla en `itemsFlow`.

---

### Error 2: Falta de anotaciones HTTP

Al ingresar al módulo Payment Ensurance, no se mostraban los registros existentes en la API debido a que los métodos de `PayenApiService.kt` no tenían definidas las anotaciones HTTP correspondientes.

Mediante Logcat se identificó la excepción `IllegalArgumentException`, indicando que las anotaciones HTTP eran requeridas.

![](imgEvidencia/error2.png)

**Solución:** Se agregaron las anotaciones HTTP y sus respectivas rutas en `PayenApiService.kt`, según la documentación de la API.

---

### Error 3: Monto incorrecto de la póliza

Al consultar los registros, el monto de las pólizas se mostraba en cero debido a que el atributo `amountPaid` no coincidía con el atributo `premium` devuelto por la API.

Mediante el debugger se comprobó que la respuesta contenía los registros, pero el atributo `amountPaid` tenía un valor de 0.0.

![](imgEvidencia/error3.png)

**Solución:** Se cambió el atributo `amountPaid` por `premium` en la entidad, el modelo y la actividad correspondiente.

---

### Error 4: Guardado incorrecto de registros

Al guardar una póliza, la aplicación indicaba que el registro se había guardado correctamente, pero no se reflejaba en la API.

Mediante el debugger se identificó una respuesta HTTP 400 debido a la ausencia del atributo `createdBy`. Además, el método `save` retornaba `true` sin validar la respuesta de la API.

![](imgEvidencia/error4.png)

**Solución:** Se obtuvo el identificador del usuario desde la sesión almacenada en Room y se agregó la validación de la respuesta de la API antes de guardar el registro.

---

### Error 5: Identificador incorrecto al actualizar

Al modificar una póliza, la API devolvía una respuesta HTTP 404 debido a que se enviaba la cédula en lugar del `recordId`.

![](imgEvidencia/error5.png)

**Solución:** Se corrigió el paso y la asignación del `recordId` entre el listado, el formulario y la entidad, para enviar el identificador correspondiente a la API.

---

### Error 6: Eliminación incorrecta de registros

Al eliminar una póliza, la información permanecía en la API debido a que se enviaba la cédula en lugar del `recordId`.

Además, el repositorio retornaba `true` sin validar la respuesta.

![](imgEvidencia/error6.png)

**Solución:** Se corrigió el identificador enviado y se agregó la validación de la respuesta de la API antes de eliminar el registro de la base de datos local.

---

## Evidencia de funcionamiento

Se presenta evidencia del aplicativo funcionando correctamente, pudiendo consultar los datos del API.

![](imgEvidencia/Evidencia.png)

---

## Malas prácticas

### 1. Se registra información sensible en Logcat

**Archivo:** `ApiClient.kt`

**Problema:** El interceptor de Retrofit está configurado con el nivel `BODY`, lo que permite registrar los encabezados y el contenido de las peticiones y respuestas de la API. Esto puede exponer información sensible, como contraseñas, tokens de autenticación y datos personales.

**Cómo lo encontré:** Al revisar la configuración de `loggingInterceptor`, observé que utiliza `HttpLoggingInterceptor.Level.BODY` sin ocultar la información sensible.

**Solución propuesta:** Limitar el registro de información al entorno de desarrollo, ocultar el encabezado `Authorization` y evitar registrar datos sensibles de las peticiones y respuestas.

---

### 2. Se pueden perder los datos locales al actualizar la base de datos

**Archivo:** `AppDatabase.kt`

**Problema:** La base de datos utiliza `fallbackToDestructiveMigration()`, lo que puede provocar que las tablas y sus datos sean eliminados cuando cambia la versión de la base de datos y no existe una migración correspondiente.

**Cómo lo encontré:** Al revisar el método `getInstance()`, observé que se utiliza `fallbackToDestructiveMigration()` durante la creación de la base de datos.

**Solución propuesta:** Implementar migraciones entre las diferentes versiones de la base de datos para conservar la información almacenada sin necesidad de eliminar las tablas existentes.

---

### 3. Se utiliza un tipo de dato numérico para almacenar el teléfono

**Archivo:** `Person.kt`

**Problema:** El atributo `phone` está definido como `Int`. Un número telefónico no requiere operaciones matemáticas y puede contener ceros iniciales, prefijos internacionales o superar la capacidad del tipo de dato utilizado.

**Cómo lo encontré:** Al revisar los atributos de la clase `Person`, observé que `phone` está declarado como `Int` en lugar de `String`.

**Solución propuesta:** Cambiar el tipo de dato del atributo `phone` a `String` y aplicar las validaciones correspondientes según el formato telefónico requerido.

---

### 4. Se habilita la navegación antes de finalizar la comprobación de la sesión

**Archivo:** `MainActivity.kt`

**Problema:** La comprobación de la sesión se realiza mediante una corrutina, pero los eventos de los botones se configuran inmediatamente. Esto puede permitir que el usuario intente ingresar a un módulo antes de que se haya comprobado la sesión y recuperado el token de autenticación.

**Cómo lo encontré:** Al revisar el método `onCreate()`, observé que se llama a `checkSession()` y después a `setupListeners()`, sin esperar a que termine la comprobación de la sesión.

**Solución propuesta:** Habilitar los botones de navegación únicamente después de comprobar que existe una sesión válida y que el token de autenticación se encuentra disponible.

---

### 5. Se cargan catálogos innecesarios durante el inicio de sesión

**Archivo:** `LoginActivity.kt`

**Problema:** Después de iniciar sesión correctamente, la aplicación realiza una consulta adicional para sincronizar el catálogo territorial. Esto puede aumentar el tiempo de inicio de sesión, incluso cuando el usuario no necesita utilizar provincias, cantones o distritos.

**Cómo lo encontré:** Al revisar el método `doLogin()`, observé que se crea una instancia de `TerritoryRepository` y se ejecuta `syncTerritory()` antes de ingresar a la pantalla principal.

**Solución propuesta:** Realizar la sincronización del catálogo territorial únicamente al ingresar a las actividades que necesitan esta información, siguiendo la carga de catálogos bajo demanda establecida en el README del proyecto.