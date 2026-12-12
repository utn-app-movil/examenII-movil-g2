## Errores, Evidencias y Soluciones 

---

### 1. Error en `LibApiService.kt`
![Error 1](Errores/Error_1.png)
- **Causa**: Se requieren anotaciones explícitas de métodos HTTP en las interfaces de servicio para construir las peticiones a la API REST de Azure.
- **Solución**: Se agregaron las anotaciones `@GET`, `@POST`, `@PUT` y `@DELETE` con sus respectivas rutas de endpoints.

---

### 2. Error en `LibViewModel.kt`
![Error 2](Errores/Error_2.png)
- **Causa**: La propiedad `lateinit var repository` no se inicializaba, provocando un fallo de `UninitializedPropertyAccessException` al intentar invocar métodos del ViewModel.
- **Solución**: Se asignó la instancia del repositorio mediante la fábrica: `val repository = RepositoryFactory.getLibRepository(application)`.

---

### 3. Error en `LibRepository.kt`
![Error 3](Errores/Error_3.png)
- **Causa**: 
  1. El catálogo de sucursales se solicitaba pero no se persistía en Room.
  2. Las operaciones CRUD enviaban datos sin el identificador del usuario logueado (`createdBy`).
- **Solución**: Se integró el almacenamiento local en Room para el catálogo (cargándose una sola vez) y se inyectó el ID de sesión del usuario en cada petición `POST`/`PUT`.

---

### 4. Error en `LibCatalogDao.kt`
![Error 4](Errores/Error_4.png)
- **Causa**: El catálogo de sedes de biblioteca no tenía ningún método, por lo que no se podía guardar ni consultar `tbl_sedes_biblioteca`.
- **Solución**: Se implementaron las consultas `@Query("SELECT * FROM tbl_sedes_biblioteca")` y `@Upsert`.

---

### 5. Error en `LibCrudActivity.kt` y Layout
![Error 5](Errores/Error_5.png)
- **Causa**: Se usaba un campo de texto libre (`EditText`) para la sucursal en lugar de un `Spinner` maestro, ademas, no se validaba que la fecha de devolución fuera mayor a la de reserva.
- **Solución**: Se cambió por un `Spinner` alimentado por el catálogo y se añadió la validación de negocio `retDate > resDate`.
