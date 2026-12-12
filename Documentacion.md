# Documentación

**Juan Daniel Venegas Téllez**

---

## Error 1: la app se cierra al entrar a Marketing

Al iniciar sesión y entrar a Marketing, la app se cierra de inmediato.

### Por qué se da

`repository` está declarado con `lateinit var` y nunca se le asigna un valor, pero `itemsFlow` lo usa en su inicializador. Eso se ejecuta cuando se construye el `MarkViewModel`, al abrir `MarkListActivity`. Kotlin lanza `UninitializedPropertyAccessException`, nada la captura y Android cierra la app.

![Error 1: repository sin inicializar](imagenes/imagen1.png)

### Solución

Inicializar el repositorio en el momento de declararlo, usando el archivo que ya existe en el proyecto (`RepositoryFactory`):

![Error 1: repositorio inicializado con RepositoryFactory](imagenes/imagen2.png)

---

## Error 2: la lista de Marketing sale vacía

La app ya no se cierra y la pantalla de Marketing abre, pero la lista sale vacía. El catálogo no carga y no se puede guardar ni borrar nada.

### Por qué se da

Retrofit necesita anotaciones (`@GET`, `@POST`, `@PUT`, `@DELETE`, `@Path`, `@Body`) para saber qué petición armar. `MarkApiService` no tiene ninguna, así que lanza la excepción en cada llamada. `MarkRepository` la captura con `try/catch`, por eso la app no se cierra, pero la lista sale vacía.

![Error 2: MarkApiService sin anotaciones](imagenes/imagen3.png)

### Solución

Agregar las anotaciones con las rutas del API.

![Error 2: MarkApiService con anotaciones y rutas del API](imagenes/imagen4.png)