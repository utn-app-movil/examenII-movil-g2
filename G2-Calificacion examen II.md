# Evaluación del Examen II – Desarrollo de Aplicaciones Móviles (Grupo 2)

**Proyecto:** `examenII-movil-g2` · **Base evaluada:** `origin/development` (commit `33eaffc`) · **Fecha de revisión:** 2026-12-14  
**Referencias:** `Examen_2_Desarrollo_Movil_g2.md`, `README.md`, `swagger.yaml`, `Rubrica_Evaluacion_IA_Android_Examen_II.md`, `analisis_uso_ia_proyecto_android.md`.

## 1. Metodología

- **Alcance:** se compararon los 23 branches individuales con el commit base `33eaffc` (todos parten de él; `main` = `development`, sin PR fusionados). Se revisaron Activities, ViewModels, repositorios, ApiServices, DAOs, entidades, layouts y recursos de cada módulo.
- **Tipo de evidencia:** análisis **estático** del código y contraste contra `swagger.yaml` y el README. **No se ejecutó** compilación, instalación ni pruebas en emulador. Por eso:
  - **E1 = 5** y **E2 = 3 ("problemas menores")** se asignan a todos los módulos **por instrucción expresa del docente**, no por una prueba ejecutada.
  - **E3 y E4 = NV (No verificable)** en todos los módulos: no se reprodujo la apertura ni la estabilidad. NV no se convierte en cero.
  - En F1–F9, "no cumple" o "parcial" se asigna solo cuando el código demuestra el defecto sin necesidad de ejecutarlo (ruta inexistente en Swagger, campo obligatorio no enviado, identificador incorrecto, persistencia local ante un rechazo). Las capturas aportadas por los estudiantes se citan como evidencia del estudiante, no reproducida.
- **Estructura de la rúbrica:** la instrucción menciona "E1–E3, F1–F8 y B1–B5", pero la rúbrica oficial (`Rubrica_Evaluacion_IA_Android_Examen_II.md`, sección 2) define **E1–E4 (20), F1–F9 (25) y B1–B4 (5) = 50**, y la misma instrucción pide verificar F1–F9 y B1–B4. Se aplicó la rúbrica oficial con sus máximos exactos.
- **Rutas:** salvo indicación, las rutas son relativas a `app/src/main/java/cr/ac/utn/examenI/` del branch del estudiante; `:N` indica la línea.
- **Nota final:** con E3 y E4 en NV, ninguna nota es definitiva. Se reporta **puntaje confirmado** (sobre 40 verificados), **puntos pendientes** (10) y **rango posible**.
- **Criterios de calificación usados para mantener la consistencia:**
  - **CRUD contra la API:** 3 = POST/PUT/DELETE/GET por `recordId` solo vía API, con `createdBy` desde `UserSessionDao` y manejo del resultado; 2 = funcional con defectos menores (409 genérico, precarga desde el DAO); 1 = existe pero falla por contrato, identificador o *fallback* local; 0 = ruta inexistente o no implementado.
  - **F2:** la consulta por id desde el DAO (en vez de `GET /{recordId}`) baja a 2 porque contradice el requerimiento "listById directamente con la API".
  - **F5:** 2 = regla del escenario validada localmente o código 409 mapeado a un mensaje específico; 1 = solo mensaje genérico o del servidor sin interpretar, o regla correcta solo contra la caché; 0 = regla incorrecta o 409 enmascarado.
  - **B2 (1 punto, binario):** 0 si hay datos de negocio codificados o dos o más textos visibles fuera de recursos.
- **Sin doble penalización:** el *fallback* local se penaliza en F1/F3/F4 (operación) y en F9 (consistencia) solo una vez por eje; los defectos heredados del proyecto base (sección 2) no se descuentan, salvo que el estudiante debiera corregirlos según el enunciado.

## 2. Defectos del proyecto base (no atribuibles a los estudiantes)

| Defecto en `33eaffc` | Efecto | Tratamiento |
|---|---|---|
| `XViewModel`: `lateinit var repository` nunca inicializado y usado en `itemsFlow` | *Crash* al abrir la lista de cada módulo | Error intencional: corregirlo era parte del examen |
| `XApiService` sin anotaciones de Retrofit | Sin llamadas HTTP | Parte del examen |
| `XRepository.save()` con *fallback* `dao.upsert` y `return true`; `delete()` ignora la API | Guarda localmente aunque la API rechace | Parte del examen: el enunciado exige conectar el CRUD a la API. Se penaliza a quien lo mantuvo |
| `XCatalogDao` vacíos; listas de catálogo codificadas en el CRUD | Sin catálogo persistido | Parte del examen (F7) |
| `ListActivity.onItemClick` envía `obj.id` (cédula) y `doDelete` usa `txtId` | PUT/DELETE/GET por cédula → 404 en la API | Parte del examen: se penaliza a quien no lo ajustó |
| `Person.phone: Int` frente a Swagger `phone: string ^\d{8}$` | Posible error de serialización | Defecto compartido en una clase restringida (`Person`): **no se penaliza** |

## 3. Archivos restringidos

| Módulo | Archivos restringidos modificados | Impacto |
|---|---|---|
| 1 App (Vernon) | `LoginActivity`, `AppDatabase` (reescrito, versión 4→2), `TerritoryDao`/`TerritoryRepository`, duplicado de `UserSessionDao`/`UserSessionEntity`, y repositorios, ApiServices y ViewModels de los 27 módulos | **Global:** si se fusiona, rompe los catálogos de todos los módulos |
| 17 Exch (Angie) | `values/strings.xml`, `values-en/strings.xml`, `values-en-rUS/strings.xml`; nuevos `util/ExchConstants.kt` y `util/ExchMessages.kt` en el paquete `util` | Local, pero viola la restricción explícita |
| 12 Sin, 23 Ens | `RepositoryFactory` (solo su propia línea) | Archivo compartido **no restringido**; cambio acotado, sin penalización |
| Resto | Ninguno detectado | — |

## 4. Evaluación por módulo

### 1. Citas — `app_` — Vernon

- **Branch:** `origin/Vernon` (nombre asignado en el enunciado: `vernon`) · **Commit evaluado:** `a71b663` · 1 commit ("examen2"), 157 archivos modificados
- **Documentación/evidencias del estudiante:** `observaciones/` con capturas y `observaciones.txt`.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 1 | Cumple parcialmente | `data/repository/AppRepository.kt:81-123` `save()`: el `AppModel` se construye sin `createdBy` (el mapeo `toRecord(userId)` existe pero no se usa). Swagger exige `createdBy` → 400 VALIDATION_ERROR, que se enmascara: `res.body()?.data ?: entity`, `dao.upsert` y `return true` (líneas 116-117); el `catch` también hace `upsert` (120-121). |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | `syncList()` (53-74) obtiene de la API y guarda en Room; `getById()` (21-22) lee del DAO, no de `GET /api/appointments/{recordId}`. La consulta individual no usa la API, como exigía el requerimiento. |
| F3 | Actualizar | 3 | 1 | Cumple parcialmente | Comparte la ruta `save()`: el PUT sale sin `createdBy` y cualquier error termina en un `upsert` local con éxito falso. |
| F4 | Eliminar | 3 | 1 | Cumple parcialmente | `delete()` (125-132): ignora el resultado de la API y ejecuta `dao.deleteById(id)` y `return true` siempre. El registro reaparece en la siguiente sincronización si la API rechazó la operación. |
| F5 | Duplicados | 2 | 0 | No cumple | No hay validación previa de APPOINTMENT_ALREADY_SCHEDULED / PATIENT_SCHEDULE_CONFLICT, y el 409 de la API queda enmascarado por el *fallback* local (no llega al usuario). |
| F6 | API REST | 3 | 1 | Cumple parcialmente | El `AppApiService` está anotado, pero el contrato se rompe (falta `createdBy`) y no se interpretan los códigos de error (400/409). |
| F7 | BD y catálogos | 3 | 2 | Cumple parcialmente | Las especialidades se devuelven directamente desde la API y los médicos se leen de `MasterCatalogDao` filtrados por especialidad. El paso "guardar → leer de BD → spinner" se cumple solo para médicos, y mediante un DAO genérico que reemplazó los catálogos de todos los módulos. |
| F8 | Validaciones | 3 | 2 | Cumple parcialmente | `AppCrudActivity.kt:140` valida los campos obligatorios y `:151` exige fecha futura. Agrega spinner de médico dependiente de especialidad (alineado al README). No valida disponibilidad del médico ni conflictos de horario. |
| F9 | Consistencia | 2 | 0 | No cumple | Persistir localmente cuando la API rechaza (save y delete) produce divergencia comprobable entre Room, la API y la interfaz. |
| B1 | Orientación a objetos | 2 | 0 | No cumple | Duplicación de entidades (`data/local/*Entity.kt` frente a `data/local/entities/*`), duplicación de `UserSessionDao`/`UserSessionEntity` en `data/local`, sobrantes `AppCrudActivityNew.kt.old`, `activity_app_crud_new.xml` y `activity_app_list_new.xml`, y un `MasterCatalogDao` genérico que acopla los 27 módulos (rompe SRP y OCP). |
| B2 | Hardcoding | 1 | 1 | Cumple | Los textos nuevos están en `values/app_appointments.xml` (no se editó `strings.xml`). |
| B3 | Inglés | 1 | 1 | Cumple | Las clases, métodos y variables están en inglés. |
| B4 | Prefijos y restricciones | 1 | 0 | No cumple | Modificó archivos restringidos: `LoginActivity` (import), `AppDatabase` (reescrito: versión 4→2, elimina las entidades de catálogo de todos los módulos), `TerritoryDao`/`TerritoryRepository`, y los repositorios, ApiServices y ViewModels de los 27 módulos y `RepositoryFactory`. |
| | **Total** | **50** | **20 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 10/25 · B: 2/5 |

**Puntos confirmados:** 20 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 20–30/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Ids de vistas con prefijo `app_`; recursos propios en `values/app_appointments.xml`.
- Extensión `AppRequest.kt` para centralizar el manejo de solicitudes en la Activity.
- El clic de la lista envía el `recordId`.

**Inconsistencias y recomendaciones:**
- **Crítico (alcance global):** la reescritura de `AppDatabase` y el `MasterCatalogDao` genérico alteran a todos los módulos. Si esta rama se fusiona, invalida el trabajo de los otros 22 estudiantes. *Recomendación:* revertir todos los cambios fuera de `app_` y usar únicamente `AppCatalogDao`.
- **`createdBy` ausente:** usar el mapeo `toRecord(userSessionDao.getSession()!!.userId)` al construir el request.
- **Fallback local:** en `save()`/`delete()` devolver `false` y mostrar `errorBody` cuando `!res.isSuccessful`; quitar los `dao.upsert`/`deleteById` del `catch`.
- **`getById`:** consultar `GET /api/appointments/{recordId}`.
- Eliminar los archivos `.old` y los layouts `_new` no referenciados.

**Análisis de uso de IA** *(no afecta la calificación)*

- Refactorización transversal de 157 archivos en un solo commit, incoherente con el alcance del módulo: típico de una herramienta que aplica cambios masivos sin acotar el alcance.
- `observaciones.txt` contiene la frase "Revisa los hallazgos con el código fuente para evitar reportar errores que no se reproduzcan en la aplicación", que tiene forma de instrucción de *prompt* pegada.
- Archivos `.old` y `_new` sobrantes, propios de iteraciones generadas y no depuradas.
- Un mapeo `toRecord(userId)` correcto que no se usa (código "de plantilla" sin integrar).
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Por qué cambió la versión de `AppDatabase` de 4 a 2 y eliminó las entidades de catálogo de otros módulos? ¿Qué efecto tiene en un dispositivo con la versión 4 instalada?
2. Muestre dónde se asigna `createdBy` en el POST. ¿Qué responde la API si falta?
3. Explique qué ocurre en `AppRepository.save()` cuando la API responde 409.
4. ¿Para qué sirve `toRecord(userId)` y por qué no se invoca?
5. *Ejercicio práctico:* corregir `delete()` para que solo elimine localmente si la API responde 2xx.

---

### 2. Control de vacunación — `vac_` — Justin

- **Branch:** `origin/DevJustin` (nombre asignado en el enunciado: `justin`) · **Commit evaluado:** `d1c7483` · 1 commit, 10 archivos
- **Documentación/evidencias del estudiante:** Sin documentación ni capturas.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 3 | Cumple | `VacRepository.kt:78-104` `save()`: obtiene `createdBy` de `userSessionDao.getSession()` (81, 153), hace POST a la API y procesa el error con `parseError` (VALIDATION_ERROR con detalle). |
| F2 | Consultar | 3 | 3 | Cumple | Lista en memoria (`MutableStateFlow`, :30) desde la API; `getById()` (:32) usa `GET /api/vaccinations/{recordId}`. |
| F3 | Actualizar | 3 | 3 | Cumple | PUT por `recordId` con `createdBy` de la sesión; recarga del registro desde la API. |
| F4 | Eliminar | 3 | 3 | Cumple | `VacCrudActivity.kt:271-276` elimina por `recordId`; `VacRepository.kt:105` solo usa la API. |
| F5 | Duplicados | 2 | 2 | Cumple | Mapea el 409 VACCINE_ALREADY_REGISTERED a `R.string.TextDuplicateData` (regla del escenario, delegada al servidor con mensaje específico). |
| F6 | API REST | 3 | 3 | Cumple | Endpoints, métodos y parámetros coinciden con Swagger; manejo del sobre `ApiResponse` y de los códigos de error. |
| F7 | BD y catálogos | 3 | 3 | Cumple | `fetchCatalog()` (:44) hace `upsert` de vacunas e intervalos de refuerzo en Room; el spinner observa flujos de Room. |
| F8 | Validaciones | 3 | 2 | Cumple parcialmente | `VacCrudActivity.kt:219-222` valida campos obligatorios y la coherencia dosis/fecha de próxima dosis; la regla dosis ≤ total y la de intervalos se delega casi por completo a la API. |
| F9 | Consistencia | 2 | 2 | Cumple | Sin escrituras locales de registros: la API es la única fuente y la lista se recarga tras cada operación. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | El ViewModel construye el repositorio directamente (no usa `RepositoryFactory`) y expone flujos del `catalogDao` (la vista conoce la capa de datos). |
| B2 | Hardcoding | 1 | 1 | Cumple | Un único literal visible (`VacCrudActivity.kt:224`); se tolera como menor. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo `Vac` en clases; no se modificaron archivos restringidos. Los ids de vistas no llevan prefijo `vac_` (observación). |
| | **Total** | **50** | **36 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 24/25 · B: 4/5 |

**Puntos confirmados:** 36 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 36–46/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- CRUD 100 % API, sin DAO (cumple exactamente el requerimiento).
- Manejo de errores granular (`parseError`).
- Selector de fecha y sugerencia de la próxima dosis.

**Inconsistencias y recomendaciones:**
- Mover el literal de `VacCrudActivity.kt:224` a recursos.
- Obtener el repositorio mediante `RepositoryFactory` e inyectarlo; exponer el catálogo desde el repositorio, no desde el DAO.
- Agregar validación local de dosis aplicadas ≤ total antes de llamar a la API.

**Análisis de uso de IA** *(no afecta la calificación)*

- Comentarios KDoc uniformes y separadores `// ---- helpers` en todos los archivos.
- Estructura muy similar a la de Stacy, Siany, Alison, Cristopher y Angie (VM que construye el repositorio con `AppDatabase.getInstance`, lista en `MutableStateFlow`).
- Un único commit sin historial evolutivo.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. Explique el flujo de `parseError`: ¿qué pasa si la API devuelve un 400 con lista de errores?
2. ¿Por qué el DAO de registros quedó marcado `@Suppress("unused")`?
3. ¿Cómo se calcula la fecha sugerida de la próxima dosis?
4. *Ejercicio práctico:* refactorizar el ViewModel para recibir el repositorio desde `RepositoryFactory`.

---

### 3. Control renovación de licencia — `lic_` — Eliana

- **Branch:** `origin/eliana` (nombre asignado en el enunciado: `Eliana`) · **Commit evaluado:** `6c868a4` · 1 commit
- **Documentación/evidencias del estudiante:** Sin documentación ni capturas.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 2 | Cumple parcialmente | `LicRepository.kt:60-120`: `createdBy` desde la sesión (65, 87) y devuelve `false` si la respuesta no es exitosa; ante 409 solo muestra un mensaje genérico. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | `syncList()` (44-52) guarda en Room (`upsertAll`, sin eliminar los obsoletos); `getById()` (22-23) lee del DAO. |
| F3 | Actualizar | 3 | 2 | Cumple parcialmente | PUT correcto con `createdBy`, pero la precarga sale del DAO. |
| F4 | Eliminar | 3 | 2 | Cumple parcialmente | `delete()` (128-139): llama a la API y borra localmente; la lista proviene de Room. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | MEDICAL_CODE_DUPLICATE no se valida localmente ni se mapea: el 409 se reporta con un mensaje genérico. |
| F6 | API REST | 3 | 2 | Cumple parcialmente | Endpoints anotados y `LicDto` creado; manejo de errores genérico. |
| F7 | BD y catálogos | 3 | 1 | Cumple parcialmente | `LicCatalogDao` sigue vacío: el catálogo solo vive en memoria y no se cumplen los pasos 2-3 (guardar y leer de BD). |
| F8 | Validaciones | 3 | 1 | Cumple parcialmente | Valida score > 65 y el formato del id, pero la selección de tipo de licencia es **única** cuando el README exige **una o más**. |
| F9 | Consistencia | 2 | 1 | Cumple parcialmente | `upsertAll` sin limpieza: los registros eliminados en la API permanecen en Room. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | Responsabilidades razonables; la consulta mediante DAO contradice la arquitectura pedida. |
| B2 | Hardcoding | 1 | 0 | No cumple | Literales en inglés en `LicCrudActivity.kt:167,175,180`. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos modificados. |
| | **Total** | **50** | **25 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 14/25 · B: 3/5 |

**Puntos confirmados:** 25 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 25–35/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Validación de score > 65 y regex del id.
- `createdBy` correcto desde `UserSessionDao`.

**Inconsistencias y recomendaciones:**
- Implementar `LicCatalogDao` (insert/select) y leer el spinner desde Room.
- Cambiar a una selección múltiple (CheckBoxes dinámicos desde el catálogo).
- Consultar `getById` en la API; reemplazar `upsertAll` por `replaceAll` transaccional o eliminar la lista local.
- Quitar los `Log.d` de depuración y mover los literales a recursos.

**Análisis de uso de IA** *(no afecta la calificación)*

- Logs de depuración y literales en inglés mezclados con UI en español: indicio de fragmentos copiados de distintas fuentes.
- Un solo commit.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Dónde se almacenan los tipos de licencia después de consultar el catálogo?
2. ¿Cómo modificaría la UI para permitir varios tipos de licencia y cómo se enviarían a la API?
3. ¿Qué ocurre en Room cuando otro usuario elimina un registro en la API?
4. *Ejercicio práctico:* implementar `LicCatalogDao.upsertAll` y `getAllFlow`.

---

### 4. Control enfermería — `med_` — Luis Díaz

- **Branch:** `origin/med_luis-diaz` (nombre asignado en el enunciado: `luis-diaz`) · **Commit evaluado:** `c343f36` · 3 commits
- **Documentación/evidencias del estudiante:** `Documentación.md` con evidencias de errores (Error_01..03).

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 2 | Cumple parcialmente | `MedRepository.kt:68-78`: `createdBy` desde la sesión (:97); `safeCall` y `extractMessage` muestran el mensaje de la API; guarda en Room solo si tuvo éxito. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | La lista se reemplaza (`replaceAll`) desde la API, pero `getById()` (:39) lee del DAO. |
| F3 | Actualizar | 3 | 2 | Cumple parcialmente | PUT con `recordId` y `createdBy`; precarga desde el DAO. |
| F4 | Eliminar | 3 | 3 | Cumple | `MedCrudActivity.kt:241-246` elimina por `recordId`; `MedRepository.kt:84-90` borra localmente solo tras el éxito de la API. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | PRESCRIPTION_ALREADY_REGISTERED no se valida localmente; se muestra el mensaje del servidor (genérico, no mapeado). |
| F6 | API REST | 3 | 3 | Cumple | Contrato correcto; `extractMessage` interpreta el cuerpo de error. |
| F7 | BD y catálogos | 3 | 3 | Cumple | Catálogo guardado con `replaceAll` en `@Transaction`; CheckBoxes dinámicos generados desde `drugsFlow` (Room). |
| F8 | Validaciones | 3 | 3 | Cumple | `MedValidator` exige presión sistólica > diastólica y al menos un medicamento (selección múltiple), además de los campos obligatorios. |
| F9 | Consistencia | 2 | 2 | Cumple | `replaceAll` mantiene la coherencia entre la API y Room. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | `MedViewModelFactory` con inyección por constructor (buena práctica), pero el nuevo `MedListAdapter` duplica el `ListAdapter` base (DiffUtil). |
| B2 | Hardcoding | 1 | 0 | No cumple | `MedValidator` y `MedListAdapter` contienen mensajes en español; `Documentación.md` (Error_03) admite haber pasado de `R.string` a literales. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **32 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 21/25 · B: 3/5 |

**Puntos confirmados:** 32 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 32–42/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Inyección de dependencias en el ViewModel.
- CheckBoxes dinámicos desde Room (requisito de selección múltiple cumplido).
- Documentación de errores encontrados.

**Inconsistencias y recomendaciones:**
- Eliminar `MedListAdapter` y reutilizar el adaptador base.
- Crear `values/med_strings.xml` para los mensajes del validador (no hacía falta modificar `strings.xml`).
- `getById` contra la API.

**Análisis de uso de IA** *(no afecta la calificación)*

- `safeCall`/`extractMessage` genéricos y `MedValidator` como `object`: patrón frecuente en código asistido, aunque también es una práctica conocida.
- La documentación muestra un proceso real de depuración (errores capturados), lo que reduce la sospecha.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Por qué creó `MedListAdapter` si ya existía un adaptador base?
2. Explique `replaceAll` con `@Transaction`: ¿qué problema evita?
3. ¿Cómo genera los CheckBoxes desde el flujo de Room y cómo recupera los seleccionados al editar?
4. *Ejercicio práctico:* mover los mensajes de `MedValidator` a un archivo de recursos propio.

---

### 5. Gestión de clientes — `cli_` — Minor

- **Branch:** `origin/minor` (nombre asignado en el enunciado: `minor`) · **Commit evaluado:** `b8fbe15` · 4 commits
- **Documentación/evidencias del estudiante:** `README-minor.md` y 24 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 1 | Cumple parcialmente | `CliRepository.kt:37-46`: `createdBy` desde la sesión, pero `services` se envía como String separado por comas cuando Swagger exige un *array* (`minItems: 1`) → 400 probable, enmascarado por el *fallback* del proyecto base (`upsert` y `return true`, incluso en el `catch` :45). |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | `syncList()` a Room; `getById()` (:16) desde el DAO. |
| F3 | Actualizar | 3 | 1 | Cumple parcialmente | `recordId = currentRecordId` (`CliCrudActivity.kt:250`) correcto, pero el mismo problema de `services` y de *fallback* local. |
| F4 | Eliminar | 3 | 1 | Cumple parcialmente | `CliCrudActivity.kt:276-281` `doDelete()` usa `txtId` (cédula) → `DELETE /api/clients/{cédula}` → 404; `CliRepository.kt:47-50` borra localmente igual y el registro reaparece al sincronizar. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | Regla correcta (corporateId único) mediante `getByCorporateId` del DAO, pero solo contra la caché local. |
| F6 | API REST | 3 | 1 | Cumple parcialmente | Tipo de dato incompatible con Swagger (`services`), sin manejo de errores HTTP. |
| F7 | BD y catálogos | 3 | 2 | Cumple parcialmente | Los servicios se guardan en Room (`upsertServices`), pero los CheckBoxes siguen codificados en el layout y el código. Provincia, cantón y distrito en cascada vía `TerritoryViewModel` (Room) ✓. |
| F8 | Validaciones | 3 | 2 | Cumple parcialmente | Cascada territorial requerida ✓ y validaciones de campos; `services` no cumple el contrato. |
| F9 | Consistencia | 2 | 0 | No cumple | *Fallback* local más delete por cédula: divergencia comprobable entre Room y la API. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | El ViewModel hace *cast* del resultado de la fábrica a `CliRepository` (acoplamiento a la implementación). |
| B2 | Hardcoding | 1 | 0 | No cumple | Cinco *toasts* con literales en español y servicios codificados. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **22 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 11/25 · B: 3/5 |

**Puntos confirmados:** 22 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 22–32/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Cascada territorial correctamente reutilizando `TerritoryViewModel`.
- Commits incrementales y documentación extensa.

**Inconsistencias y recomendaciones:**
- Enviar `services` como `List<String>` (ajustar el DTO o el converter de Room).
- Eliminar el *fallback* local del repositorio base y propagar los errores.
- `doDelete()` con `currentRecordId`.
- Generar los CheckBoxes desde el catálogo en Room.

**Análisis de uso de IA** *(no afecta la calificación)*

- Sin indicios fuertes: la mezcla de soluciones correctas (territorio) e incompletas (servicios codificados) sugiere trabajo manual incremental.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Qué tipo de dato exige Swagger para `services` y qué envía su app?
2. ¿Qué identificador recibe `delete()` y qué endpoint se invoca?
3. ¿Qué ocurre si la API responde 400 en `save()`?
4. *Ejercicio práctico:* construir los CheckBoxes de servicios desde el flujo de Room.

---

### 6. Registro Vuelos — `fli_` — Julian

- **Branch:** `origin/devJulian` (nombre asignado en el enunciado: `julian`) · **Commit evaluado:** `5f1daee` · 6 commits incrementales (*conventional commits*)
- **Documentación/evidencias del estudiante:** Sin documentación ni capturas.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 0 | No cumple | `FliApiService`: rutas `api/fli`, `api/fli/catalog` y `api/fli/{id}`; Swagger define `/api/flights` → 404. `FliRepository.kt:71-82` cae al *fallback* local (`upsert`, `return true`). |
| F2 | Consultar | 3 | 1 | Cumple parcialmente | `syncList()` (:62) consulta una ruta inexistente; la lista solo muestra datos locales. |
| F3 | Actualizar | 3 | 0 | No cumple | Ruta incorrecta y modelo sin `recordId` (`FliCrudActivity.kt:154`) → el PUT no puede llegar a la API. |
| F4 | Eliminar | 3 | 0 | No cumple | `doDelete()` (`FliCrudActivity.kt:179-184`) usa la cédula y la ruta incorrecta; `FliRepository.kt:84-87` borra localmente siempre. |
| F5 | Duplicados | 2 | 0 | No cumple | No se valida PASSENGER_ALREADY_BOOKED ni FLIGHT_NUMBER_CONFLICT, y el 409 nunca llega. |
| F6 | API REST | 3 | 0 | No cumple | Las rutas no coinciden con Swagger (`/api/flights`). |
| F7 | BD y catálogos | 3 | 0 | No cumple | Las aerolíneas se mapean a `FliAirportCatalogEntity` y se guardan en la tabla de aeropuertos; las consultas de aerolíneas leen de `tbl_aeropuertos`; los spinners del CRUD usan la lista codificada `countries` y los flujos del catálogo se recolectan con cuerpos vacíos (`observeCatalogFromRoom`). |
| F8 | Validaciones | 3 | 1 | Cumple parcialmente | Campos obligatorios (:133) y fecha futura (:149); no valida origen ≠ destino. |
| F9 | Consistencia | 2 | 0 | No cumple | Todo persiste solo localmente. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | Estructura base respetada, pero hay errores de mapeo entre entidades. |
| B2 | Hardcoding | 1 | 0 | No cumple | Lista `countries` codificada y 4 literales. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés (con erratas `upserAirports` y `upserAirlines`). |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **13 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 2/25 · B: 3/5 |

**Puntos confirmados:** 13 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 13–23/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Historial de commits incremental y descriptivo (el mejor proceso de control de versiones del grupo).

**Inconsistencias y recomendaciones:**
- Corregir las rutas a `/api/flights`, `/api/flights/catalog` y `/api/flights/{recordId}`.
- Separar las entidades y DAOs de aeropuertos y aerolíneas.
- Poblar los spinners desde los flujos de Room y validar origen ≠ destino.
- Corregir las erratas `upser*`.

**Análisis de uso de IA** *(no afecta la calificación)*

- Los errores de mapeo y las erratas sugieren escritura manual; no hay indicios de generación automática.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Qué ruta documenta Swagger para los vuelos? ¿Probó alguna llamada?
2. ¿En qué tabla quedan guardadas las aerolíneas?
3. ¿Por qué los recolectores de `observeCatalogFromRoom` están vacíos?
4. *Ejercicio práctico:* corregir `FliApiService` y comprobar con Logcat la respuesta del GET.

---

### 7. Alquileres — `rent_` — José

- **Branch:** `origin/devjose` (nombre asignado en el enunciado: `jose`) · **Commit evaluado:** `6e635dc` · 2 commits
- **Documentación/evidencias del estudiante:** `readmeexamen2.md` y 9 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 1 | Cumple parcialmente | `RentRepository.kt:33-39` es el repositorio base sin cambios: no envía `createdBy` (→ 400) y el *fallback* guarda localmente. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | `syncList()` a Room; `getById()` (:16) desde el DAO. |
| F3 | Actualizar | 3 | 1 | Cumple parcialmente | Mismo problema que F1; el modelo no lleva `recordId` (`RentCrudActivity.kt:197`). |
| F4 | Eliminar | 3 | 1 | Cumple parcialmente | `doDelete()` (`RentCrudActivity.kt:227-232`) usa la cédula; `RentRepository.kt:41-44` borra localmente siempre. |
| F5 | Duplicados | 2 | 0 | No cumple | PROPERTY_ALREADY_RENTED no se valida y el 409 queda enmascarado. |
| F6 | API REST | 3 | 1 | Cumple parcialmente | Servicio anotado, contrato incompleto (`createdBy`) y sin manejo de errores. |
| F7 | BD y catálogos | 3 | 1 | Cumple parcialmente | `RentCatalogDao` agregado pero sin uso; la lista `propertyCodes` está codificada. Cascada territorial desde Room ✓ (`syncTerritory`). |
| F8 | Validaciones | 3 | 1 | Cumple parcialmente | Solo campos obligatorios (:192); no valida fin > inicio ni depósito ≥ 50 %. |
| F9 | Consistencia | 2 | 0 | No cumple | Divergencia por el *fallback* local. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | El ViewModel mantiene `lateinit var repository`, inicializado en `init` (funciona, pero es frágil). |
| B2 | Hardcoding | 1 | 0 | No cumple | Lista `propertyCodes` codificada. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **19 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 8/25 · B: 3/5 |

**Puntos confirmados:** 19 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 19–29/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Cascada territorial funcional.
- Corrigió el *crash* del `lateinit`.

**Inconsistencias y recomendaciones:**
- Agregar `createdBy` desde `UserSessionDao` en `save()`.
- Usar `RentCatalogDao` para guardar y leer propiedades.
- Validar fechas y depósito; quitar el *fallback* local.

**Análisis de uso de IA** *(no afecta la calificación)*

- Avance limitado sobre la base; no se observan patrones de generación automática.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Dónde se envía `createdBy` en su POST?
2. ¿Para qué creó `RentCatalogDao` y por qué no se usa?
3. ¿Cómo valida que el depósito sea al menos el 50 %?
4. *Ejercicio práctico:* reemplazar `propertyCodes` por datos de Room.

---

### 8. Eventos — `eve_` — Daniel

- **Branch:** `origin/devDaniel` (nombre asignado en el enunciado: `daniel`) · **Commit evaluado:** `5da9d34` · 3 commits
- **Documentación/evidencias del estudiante:** `app/Errores.md` y 3 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 2 | Cumple parcialmente | `EveRepository.kt:59-73`: `createdBy` desde la sesión (61-63), solo API; devuelve `isSuccessful` (409 genérico). |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | Lista en memoria desde la API ✓; `getById()` (:18) invoca `api.getAll()` y busca `it.id == id` (cédula) → ambiguo cuando una persona tiene varios registros. |
| F3 | Actualizar | 3 | 2 | Cumple parcialmente | PUT por `currentRecordId`; la precarga puede tomar un registro equivocado (por el problema de F2). |
| F4 | Eliminar | 3 | 3 | Cumple | `doDelete()` (`EveCrudActivity.kt:189-194`) usa `currentRecordId`; solo API. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | SEAT_ALREADY_TAKEN y ALREADY_REGISTERED_FOR_EVENT no se validan; mensaje genérico. |
| F6 | API REST | 3 | 2 | Cumple parcialmente | Contrato correcto; `getById` no usa `/{recordId}`. |
| F7 | BD y catálogos | 3 | 2 | Cumple parcialmente | Las sedes se guardan en Room y el CRUD las lee con `getLocalVenues` ✓; `eventTypes` sigue codificado ("Teatro", "Cine", "Concierto", "Conferencia"). |
| F8 | Validaciones | 3 | 1 | Cumple parcialmente | Campos obligatorios (:146) y fecha futura (:157); **falta la cascada provincia/cantón/distrito requerida para Eve**. |
| F9 | Consistencia | 2 | 1 | Cumple parcialmente | La API es la fuente, pero la precarga ambigua puede sobrescribir un registro distinto. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | Separación razonable; la entidad cambia `phone` a String con `@SerializedName`, en contraste con el `Person` base. |
| B2 | Hardcoding | 1 | 0 | No cumple | `eventTypes` codificado y logs `EVE_DEBUG`. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **27 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 16/25 · B: 3/5 |

**Puntos confirmados:** 27 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 27–37/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Patrón requerido para las sedes (lista → Room → CRUD).
- Delete correcto por `recordId`.

**Inconsistencias y recomendaciones:**
- `getById` con `GET /api/events/{recordId}` y pasar el `recordId` desde la lista.
- Cargar `eventTypes` desde el catálogo en Room.
- Agregar los spinners territoriales en cascada.
- Quitar los logs de depuración.

**Análisis de uso de IA** *(no afecta la calificación)*

- Documentación de errores reales (`Errores.md`); no hay indicios fuertes.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Qué pasa en `getById` si la misma cédula tiene dos inscripciones?
2. ¿Por qué `eventTypes` no sale del catálogo?
3. ¿Qué requisito territorial del README no se implementó?
4. *Ejercicio práctico:* agregar la cascada provincia/cantón/distrito reutilizando `TerritoryViewModel`.

---

### 9. Farmacia — `pha_` — Ariana

- **Branch:** `origin/ariana` (nombre asignado en el enunciado: `ariana`) · **Commit evaluado:** `92224c5` · 1 commit
- **Documentación/evidencias del estudiante:** Sin documentación ni capturas.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 2 | Cumple parcialmente | `PhaRepository.kt:76-126`: `createdBy` desde la sesión (81, 90), solo API; `medicineCode = "MED-001"` codificado → todas las ventas llevan el mismo código. |
| F2 | Consultar | 3 | 3 | Cumple | Lista desde la API; `getById()` (:22) por `/{recordId}`; el clic envía el `recordId`. |
| F3 | Actualizar | 3 | 3 | Cumple | PUT por `recordId` con `createdBy`. |
| F4 | Eliminar | 3 | 3 | Cumple | `doDelete()` (`PhaCrudActivity.kt:247-257`) por `recordId`, solo API. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | SALE_ALREADY_REGISTERED no se valida localmente; 409 genérico. |
| F6 | API REST | 3 | 3 | Cumple | Contrato correcto; se creó `PhaDto`. |
| F7 | BD y catálogos | 3 | 2 | Cumple parcialmente | Catálogo guardado en Room; la visibilidad de los CheckBoxes depende del catálogo, pero sus nombres están codificados en el layout. |
| F8 | Validaciones | 3 | 1 | Cumple parcialmente | Campos obligatorios (:179) y al menos un medicamento (:198); `medicineCode` fijo y sin validación de fecha no futura. |
| F9 | Consistencia | 2 | 2 | Cumple | La API es la fuente única. |
| B1 | Orientación a objetos | 2 | 2 | Cumple | Responsabilidades bien separadas. |
| B2 | Hardcoding | 1 | 0 | No cumple | `MED-001`, nombres de CheckBoxes y 4 literales. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **32 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 20/25 · B: 4/5 |

**Puntos confirmados:** 32 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 32–42/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- CRUD 100 % API con `recordId` correcto en todo el flujo.

**Inconsistencias y recomendaciones:**
- Derivar `medicineCode` del catálogo seleccionado.
- Generar los CheckBoxes dinámicamente desde Room.
- Validar fecha no futura; quitar los logs de depuración.

**Análisis de uso de IA** *(no afecta la calificación)*

- Un solo commit con implementación completa del repositorio; patrón estructural común con otros módulos (indicio débil).
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Qué valor de `medicineCode` envía cada venta y por qué?
2. ¿Cómo se decide qué CheckBox se muestra?
3. ¿Qué responde la API ante una venta duplicada y qué ve el usuario?
4. *Ejercicio práctico:* generar los CheckBoxes desde el flujo de Room.

---

### 10. Reclutamiento — `recru_` — Stacy

- **Branch:** `origin/stacy` (nombre asignado en el enunciado: `stacy`) · **Commit evaluado:** `005ec36` · 1 commit
- **Documentación/evidencias del estudiante:** `EXAMEN02_STACY.md` y 4 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 3 | Cumple | `RecruRepository.kt:92-150`: sesión obligatoria (:97), POST a la API y muestra del mensaje de la API (ALREADY_APPLIED). |
| F2 | Consultar | 3 | 3 | Cumple | Lista desde la API; `getById()` (:25) por `/{recordId}`. |
| F3 | Actualizar | 3 | 3 | Cumple | PUT por `recordId` con `createdBy`. |
| F4 | Eliminar | 3 | 3 | Cumple | `doDelete()` (`RecruCrudActivity.kt:255-268`) por `recordId`. |
| F5 | Duplicados | 2 | 2 | Cumple | Muestra ALREADY_APPLIED y agrega la regla "cédula pertenece a otra persona". |
| F6 | API REST | 3 | 2 | Cumple parcialmente | El cuerpo es un `mapOf<String, Any>` (tipado débil, propenso a errores de nombre de campo). |
| F7 | BD y catálogos | 3 | 3 | Cumple | Vacantes y grados guardados en Room; los spinners leen de Room. |
| F8 | Validaciones | 3 | 2 | Cumple parcialmente | Campos obligatorios ✓; la regla grado ≥ grado requerido no se valida localmente; valores por defecto `"ENTREVISTADO"`/`"BACHILLER"`. |
| F9 | Consistencia | 2 | 2 | Cumple | La API es la fuente única. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | El ViewModel construye el repositorio directamente; el `mapOf` evita el tipado del modelo. |
| B2 | Hardcoding | 1 | 0 | No cumple | Literales en español en el repositorio y valores por defecto codificados. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **34 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 23/25 · B: 3/5 |

**Puntos confirmados:** 34 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 34–44/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Flujo requerido completo (catálogo → Room → spinner; CRUD vía API).

**Inconsistencias y recomendaciones:**
- Reemplazar `mapOf` por un DTO tipado.
- Validar grado ≥ requerido con el catálogo.
- Mover los mensajes del repositorio a recursos.

**Análisis de uso de IA** *(no afecta la calificación)*

- Estructura casi idéntica a la de Train (Siany): `mapOf`, `MutableStateFlow`, ViewModel que construye el repositorio. Puede indicar una fuente común (IA o compañero); es solo un indicio.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Por qué usó `mapOf` en lugar del modelo?
2. Explique de dónde sale el mensaje ALREADY_APPLIED.
3. ¿Cómo validaría el grado mínimo con el catálogo?
4. *Ejercicio práctico:* crear `RecruRequest` y usarlo en el POST.

---

### 11. Subasta — `bid_` — Derian

- **Branch:** `origin/derian` (nombre asignado en el enunciado: `derian`) · **Commit evaluado:** `d06558a` · 1 commit ("Examen 2 'terminado:c'")
- **Documentación/evidencias del estudiante:** `Mi-Readme.md` y 8 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 3 | Cumple | `BidRepository.kt:52-64`: `createdBy` desde la sesión, solo API, mediante `bidCall`/`bidOk`. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | Lista desde la API ✓, pero `BidListActivity` (sin cambios respecto a la base) envía `obj.id` (cédula) y `getById()` (:28) invoca `api.getById` → `/api/bids/{cédula}` → 404 ("No se encontró la oferta"). |
| F3 | Actualizar | 3 | 1 | Cumple parcialmente | Al no poder cargar la oferta existente, la edición queda bloqueada. |
| F4 | Eliminar | 3 | 1 | Cumple parcialmente | `doDelete()` (`BidCrudActivity.kt:261-266`) recibe la cédula → 404. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | BIDDER_ALREADY_WINNING y ARTICLE_ALREADY_AWARDED se muestran como el texto crudo "HTTP 409 {json}". |
| F6 | API REST | 3 | 2 | Cumple parcialmente | Contrato correcto, pero el identificador es incorrecto en GET/DELETE y los errores se muestran sin procesar. |
| F7 | BD y catálogos | 3 | 3 | Cumple | `bidReplaceCatalog` en `@Transaction`; el CRUD lee de Room. |
| F8 | Validaciones | 3 | 3 | Cumple | Valida localmente monto > máximo previo + incremento mínimo. |
| F9 | Consistencia | 2 | 1 | Cumple parcialmente | Las operaciones sobre registros existentes fallan. |
| B1 | Orientación a objetos | 2 | 2 | Cumple | Buena encapsulación (`bidCall`). |
| B2 | Hardcoding | 1 | 0 | No cumple | 5 literales. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés (comentarios en español). |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo aplicado incluso a los métodos; sin archivos restringidos. |
| | **Total** | **50** | **29 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 17/25 · B: 4/5 |

**Puntos confirmados:** 29 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 29–39/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Repositorio sólido y regla de puja implementada localmente.

**Inconsistencias y recomendaciones:**
- En `BidListActivity.onItemClick` enviar `obj.recordId` (el cambio de una línea desbloquea F3/F4).
- Parsear `errorBody` y mostrar solo `message`.

**Análisis de uso de IA** *(no afecta la calificación)*

- Mensaje de commit y nombre del README casi idénticos a los de Cristopher ("terminado:C", `MI-README.md`): indica coordinación entre ambos o una plantilla común, no necesariamente IA.
- Funciones auxiliares con prefijo uniforme (`bidCall`, `bidOk`, `bidReplaceCatalog`).
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Qué identificador envía la lista al CRUD y cuál espera `getById`?
2. Muestre una edición exitosa de una oferta existente.
3. Explique el cálculo del monto mínimo válido.
4. *Ejercicio práctico:* corregir el `putExtra` y demostrar el PUT.

---

### 12. SINPE — `sin_` — Josué

- **Branch:** `origin/josue` (nombre asignado en el enunciado: `josue`) · **Commit evaluado:** `0334abc` · 1 commit
- **Documentación/evidencias del estudiante:** `DOCUMENTACION.MD` y 13 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 2 | Cumple parcialmente | `SinRepository.kt:49-57`: `createdBy` desde la sesión, solo API; 409 genérico. |
| F2 | Consultar | 3 | 3 | Cumple | Lista desde la API; `getById()` (:24) por `/{recordId}`; el clic envía el `recordId`. |
| F3 | Actualizar | 3 | 3 | Cumple | PUT por `recordId`. |
| F4 | Eliminar | 3 | 3 | Cumple | `doDelete()` (`SinCrudActivity.kt:183-188`) por el id actual (`recordId`). |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | TRANSFER_ALREADY_REGISTERED no se valida localmente; mensaje genérico. |
| F6 | API REST | 3 | 3 | Cumple | Contrato correcto; repositorio sin DAO (exactamente lo pedido). |
| F7 | BD y catálogos | 3 | 3 | Cumple | Bancos guardados en Room y el spinner lee de Room. |
| F8 | Validaciones | 3 | 2 | Cumple parcialmente | Teléfonos de 8 dígitos (:125-126), distintos entre sí, fecha no futura (:141); el límite (:147) es por transacción y no la suma diaria. |
| F9 | Consistencia | 2 | 2 | Cumple | La API es la fuente única. |
| B1 | Orientación a objetos | 2 | 2 | Cumple | Repositorio limpio; modificó `RepositoryFactory` solo en su línea (archivo compartido no restringido). |
| B2 | Hardcoding | 1 | 0 | No cumple | Literales en inglés. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **34 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 22/25 · B: 4/5 |

**Puntos confirmados:** 34 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 34–44/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Arquitectura exactamente conforme al requerimiento.

**Inconsistencias y recomendaciones:**
- Calcular el límite diario sumando las transferencias del día por teléfono de origen.
- Mapear el 409 a un mensaje específico; mover los textos a recursos.

**Análisis de uso de IA** *(no afecta la calificación)*

- Implementación limpia y compacta en un solo commit; el patrón no es concluyente.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Cómo calcularía el límite diario acumulado?
2. ¿Por qué modificó `RepositoryFactory`?
3. ¿Qué ocurre si los dos teléfonos son iguales?
4. *Ejercicio práctico:* implementar la validación del acumulado diario.

---

### 13. Nómina — `pay_` — Clarence

- **Branch:** `origin/clarence` (nombre asignado en el enunciado: `clarence`) · **Commit evaluado:** `c5fae1b` · 4 commits
- **Documentación/evidencias del estudiante:** `EVIDENCIA.md` y 9 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 1 | Cumple parcialmente | `createdBy = "USR-001"` codificado en `PayCrudActivity` → CREATED_BY_MISMATCH para otros usuarios; `PayRepository.kt:47-53` mantiene el *fallback* local. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | `syncList()` a Room; `getById()` (:16) desde el DAO. |
| F3 | Actualizar | 3 | 1 | Cumple parcialmente | Sin `recordId` en el modelo (`PayCrudActivity.kt:120`); *fallback* local. |
| F4 | Eliminar | 3 | 1 | Cumple parcialmente | `doDelete()` (:147-152) usa la cédula; `PayRepository.kt:55-58` borra localmente siempre. |
| F5 | Duplicados | 2 | 0 | No cumple | EMPLOYEE_ALREADY_IN_PAYROLL no se valida y queda enmascarado. |
| F6 | API REST | 3 | 1 | Cumple parcialmente | Contrato incumplido (`createdBy`) y sin manejo de errores. |
| F7 | BD y catálogos | 3 | 1 | Cumple parcialmente | Puestos guardados (`@Insert REPLACE`), pero la lista inicial del spinner está codificada y `fetchCatalog` devuelve primero los nombres de la API. |
| F8 | Validaciones | 3 | 1 | Cumple parcialmente | Deducciones codificadas (`grossSalary * 0.1067`, `extraHours * 5000.0`) en lugar del catálogo; Swagger indica que el servidor las calcula. |
| F9 | Consistencia | 2 | 0 | No cumple | Divergencia entre Room y la API. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | Lógica de negocio en la Activity. |
| B2 | Hardcoding | 1 | 0 | No cumple | `USR-001`, 0.1067 y 5000.0 codificados. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **19 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 8/25 · B: 3/5 |

**Puntos confirmados:** 19 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 19–29/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Commits incrementales y documentación de evidencias.

**Inconsistencias y recomendaciones:**
- Tomar `createdBy` de `UserSessionDao`.
- Eliminar el cálculo local de deducciones (lo hace el servidor) o leerlas del catálogo.
- Delete por `recordId`; eliminar el *fallback*.

**Análisis de uso de IA** *(no afecta la calificación)*

- Sin indicios fuertes; los valores fijos sugieren trabajo manual.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Por qué `createdBy` es `USR-001`? ¿Qué pasa si inicia sesión otro usuario?
2. ¿De dónde provienen 0.1067 y 5000?
3. ¿Qué identificador usa el delete?
4. *Ejercicio práctico:* reemplazar `USR-001` por la sesión.

---

### 14. Inventario — `inv_` — Alison

- **Branch:** `origin/Alison` (nombre asignado en el enunciado: `alison`) · **Commit evaluado:** `4de8155` · 1 commit
- **Documentación/evidencias del estudiante:** `DOCUMENTACION.md` (404 líneas) y 38 imágenes; `img/desktop.ini` versionado por error.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 2 | Cumple parcialmente | `InvRepository.kt:71-93`: sesión obligatoria, POST a la API; 409 genérico. |
| F2 | Consultar | 3 | 3 | Cumple | Lista desde la API; `getById()` (:20) vía API. |
| F3 | Actualizar | 3 | 3 | Cumple | PUT por `recordId` con `createdBy`. |
| F4 | Eliminar | 3 | 3 | Cumple | `doDelete()` (`InvCrudActivity.kt:216-221`) por `recordId`. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | PRODUCT_CODE_CONFLICT y ENTRY_ALREADY_REGISTERED no se validan localmente. |
| F6 | API REST | 3 | 2 | Cumple parcialmente | El cuerpo se arma como `JsonObject` de Gson (tipado débil). |
| F7 | BD y catálogos | 3 | 3 | Cumple | La lista ejecuta `fetchCatalog` y `syncList`; el CRUD lee proveedores de Room (`getLocalSuppliers`). |
| F8 | Validaciones | 3 | 3 | Cumple | Id de 9-12 dígitos, email, teléfono, costo > 0, proveedor y fecha no futura. |
| F9 | Consistencia | 2 | 2 | Cumple | La API es la fuente única. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | El ViewModel construye el repositorio; `JsonObject` en lugar de DTO. |
| B2 | Hardcoding | 1 | 0 | No cumple | 8 literales en español. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **33 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 22/25 · B: 3/5 |

**Puntos confirmados:** 33 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 33–43/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- El patrón requerido se cumple completo; validaciones robustas; documentación exhaustiva.

**Inconsistencias y recomendaciones:**
- Reemplazar `JsonObject` por un DTO.
- Mapear el 409; mover los textos a recursos; quitar `desktop.ini` del repositorio.

**Análisis de uso de IA** *(no afecta la calificación)*

- Documentación muy extensa y uniforme (404 líneas) y estructura común con Vac/Recru/Train/Ship: indicio moderado, no concluyente.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Por qué construyó el cuerpo con `JsonObject`?
2. Explique el flujo `getLocalSuppliers` → spinner.
3. ¿Cómo maneja un código de producto duplicado?
4. *Ejercicio práctico:* crear `InvRequest` tipado.

---

### 15. Naviera — `ship_` — Cristopher

- **Branch:** `origin/Cristopher` (nombre asignado en el enunciado: `cristopher`) · **Commit evaluado:** `70e45df` · 2 commits ("Examen2 'terminado:C'", "Retoques finales")
- **Documentación/evidencias del estudiante:** `MI-README.md` y 6 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 3 | Cumple | `ShipRepository.kt:64-88`: sesión obligatoria (:66), `ShipRequestDto` y `createdBy` (:81); verificación previa `containerExists`. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | Lista desde la API; `getById()` (:21) no verifica `isSuccessful`. |
| F3 | Actualizar | 3 | 3 | Cumple | PUT por `recordId`. |
| F4 | Eliminar | 3 | 3 | Cumple | `doDelete()` (`ShipCrudActivity.kt:226-231`) por `recordId`. |
| F5 | Duplicados | 2 | 2 | Cumple | CONTAINER_NUMBER_DUPLICATE verificado vía API (`containerExists`). |
| F6 | API REST | 3 | 2 | Cumple parcialmente | DTO tipado; el manejo de errores es parcial (`getById`, 409 genérico). |
| F7 | BD y catálogos | 3 | 3 | Cumple | Reglas del catálogo (rango de temperatura, peso máximo, refrigeración) leídas de Room. |
| F8 | Validaciones | 3 | 3 | Cumple | Campos obligatorios, email, peso > 0, fecha y reglas de carga desde el catálogo. |
| F9 | Consistencia | 2 | 2 | Cumple | La API es la fuente única. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | El ViewModel construye el repositorio directamente. |
| B2 | Hardcoding | 1 | 0 | No cumple | Literales en la Activity. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **34 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 23/25 · B: 3/5 |

**Puntos confirmados:** 34 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 34–44/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- La validación de negocio usa el catálogo local, tal como se pedía.

**Inconsistencias y recomendaciones:**
- Verificar `isSuccessful` en `getById`.
- Inyectar el repositorio vía `RepositoryFactory`; mover los textos a recursos.

**Análisis de uso de IA** *(no afecta la calificación)*

- Mensajes de commit y README casi idénticos a los de Derian: posible fuente compartida.
- Estructura común con Vac/Recru/Inv.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Cómo funciona `containerExists`? ¿Qué endpoint usa?
2. ¿De dónde obtiene el rango de temperatura?
3. ¿Qué ocurre si `getById` recibe un 404?
4. *Ejercicio práctico:* manejar el error de `getById` mostrando el mensaje de la API.

---

### 16. Biblioteca — `lib_` — Ana Rutth

- **Branch:** `origin/AnaRutth` (nombre asignado en el enunciado: `ana`) · **Commit evaluado:** `e0f231f` · 1 commit
- **Documentación/evidencias del estudiante:** `ERRORES_EVIDENCIA.md` y 15 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 2 | Cumple parcialmente | `LibRepository.kt:63-83`: `createdBy` de la sesión con respaldo `"USR-001"` (:65-67). |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | Lista desde la API en memoria; `getById()` (:20) busca por `id` **o** `recordId` (ambiguo). |
| F3 | Actualizar | 3 | 1 | Cumple parcialmente | `LibModel(` en `LibCrudActivity.kt:146` no asigna `recordId` → el PUT apunta a la cédula (defecto probable por análisis estático; confirmar en ejecución). |
| F4 | Eliminar | 3 | 1 | Cumple parcialmente | `doDelete()` (`LibCrudActivity.kt:171-176`) envía `txtId` (cédula) → `DELETE /api/books/{cédula}` → 404. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | BOOK_ALREADY_RESERVED no se valida; mensaje genérico. |
| F6 | API REST | 3 | 2 | Cumple parcialmente | Endpoints correctos; identificador incorrecto en PUT/DELETE. |
| F7 | BD y catálogos | 3 | 1 | Cumple parcialmente | `fetchCatalog()` (:34) devuelve la caché local si no está vacía → el catálogo nunca se refresca; los CheckBoxes de libros están codificados. |
| F8 | Validaciones | 3 | 2 | Cumple parcialmente | Fecha de devolución > fecha de reserva ✓; `maxLoanDays` no se valida. |
| F9 | Consistencia | 2 | 1 | Cumple parcialmente | Operaciones sobre registros existentes inconsistentes. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | Responsabilidades aceptables. |
| B2 | Hardcoding | 1 | 0 | No cumple | `USR-001`, libros y literales en inglés. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **24 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 13/25 · B: 3/5 |

**Puntos confirmados:** 24 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 24–34/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Documentación de errores con evidencia.

**Inconsistencias y recomendaciones:**
- Usar `currentRecordId` en update y delete.
- Refrescar siempre el catálogo desde la API al entrar a la lista.
- Eliminar el respaldo `USR-001`.

**Análisis de uso de IA** *(no afecta la calificación)*

- Sin indicios fuertes.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Qué identificador recibe `api.delete`?
2. ¿Cuándo se actualiza el catálogo si ya hay datos en Room?
3. ¿Por qué existe el respaldo `USR-001`?
4. *Ejercicio práctico:* corregir el delete con `recordId`.

---

### 17. Tipo de cambio — `exch_` — Angie

- **Branch:** `origin/devAngieSalas` (nombre asignado en el enunciado: `Angie`) · **Commit evaluado:** `68c060e` · 19 commits entre las 19:47 y las 20:02, uno por archivo, todos "AngieSalas-Exchange"
- **Documentación/evidencias del estudiante:** Imágenes de evidencia (incluye `10-ubicacion-google-maps.png` y `11-ubicacion-whatsapp-6-14pm.png`).

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 3 | Cumple | `ExchRepository.kt:100-118` `saveExchange()`: `createdBy` de la sesión; resultado `ExchResult` con mensaje de la API. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | Lista reemplazada desde la API; `getById()` (:42) desde el DAO (`getByRecordId`). |
| F3 | Actualizar | 3 | 2 | Cumple parcialmente | PUT correcto; precarga desde el DAO. |
| F4 | Eliminar | 3 | 3 | Cumple | `deleteExchange(recordId)` (:120-129) vía API y luego local. |
| F5 | Duplicados | 2 | 2 | Cumple | Duplicado (misma persona + fecha y hora) verificado localmente y mapeo de EXCHANGE_ALREADY_REGISTERED a `TextDuplicateData`. |
| F6 | API REST | 3 | 3 | Cumple | Contrato correcto; mapeo de mensajes de la API. |
| F7 | BD y catálogos | 3 | 3 | Cumple | Catálogo con `replaceCatalog`; el CRUD lee de Room. |
| F8 | Validaciones | 3 | 3 | Cumple | Límite diario y moneda ≠ CRC; `ExchValidator`/`ExchFormData`. |
| F9 | Consistencia | 2 | 2 | Cumple | `replaceAll` coherente. |
| B1 | Orientación a objetos | 2 | 2 | Cumple | Diseño destacado: `ExchResult` sellado, `IExchRepository` que extiende `IBaseRepository` (ISP/OCP). |
| B2 | Hardcoding | 1 | 0 | No cumple | Respaldo `"USR-022"` (:102) y constantes. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 0 | No cumple | **Modificó `strings.xml` (restringido)** en `values`, `values-en` y `values-en-rUS` (+30 líneas cada uno) y agregó `util/ExchConstants.kt` y `util/ExchMessages.kt` en el paquete `util` (restringido). |
| | **Total** | **50** | **34 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 23/25 · B: 3/5 |

**Puntos confirmados:** 34 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 34–44/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- El diseño orientado a objetos más elaborado del grupo.

**Inconsistencias y recomendaciones:**
- Revertir `strings.xml` y crear `values/exch_strings.xml`.
- Mover `ExchConstants` y `ExchMessages` al paquete del módulo.
- `getById` contra la API; eliminar `USR-022`.
- Reemplazar `viewModelScope.async{}.await()` por `suspend` directo.

**Análisis de uso de IA** *(no afecta la calificación)*

- 19 commits en 15 minutos, uno por archivo, con el mismo mensaje: los archivos se subieron ya terminados, sin evolución visible (indicio de código producido fuera del repositorio).
- Arquitectura sofisticada (`sealed class`, interfaz extendida, validador) superior al promedio, con idioms poco usuales (`async{}.await()` inmediato).
- Las capturas con nombres de ubicación y hora parecen evidencia de autoría; deben validarse en la defensa.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. Explique por qué `IExchRepository` extiende `IBaseRepository` y qué principio SOLID aplica.
2. ¿Qué diferencia hay entre `viewModelScope.async{}.await()` y llamar la función `suspend` directamente?
3. ¿Por qué modificó `strings.xml` si estaba restringido?
4. ¿Por qué hay 19 commits con el mismo mensaje en 15 minutos?
5. *Ejercicio práctico:* agregar un nuevo caso a `ExchResult` y manejarlo en la Activity.

---

### 18. Capacitación — `train_` — Siany

- **Branch:** `origin/Siany` (nombre asignado en el enunciado: `siany`) · **Commit evaluado:** `b369198` · 1 commit
- **Documentación/evidencias del estudiante:** `TRAIN_ERRORS.md` e imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 2 | Cumple parcialmente | `TrainRepository.kt:106-146`: sesión ✓; el cuerpo `mapOf` envía `status`/`completionDate` (fuera del esquema); la selección de varios cursos guarda N registros en un ciclo (guardados parciales). |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | Lista desde la API; `getById()` (:25) mediante `getAll` y búsqueda por `recordId` (correcto pero ineficiente). |
| F3 | Actualizar | 3 | 2 | Cumple parcialmente | PUT por `recordId`; mismo cuerpo débil. |
| F4 | Eliminar | 3 | 3 | Cumple | `doDelete()` (`TrainCrudActivity.kt:463-480`) por `recordId`, vía API. |
| F5 | Duplicados | 2 | 2 | Cumple | COURSE_ALREADY_APPROVED implementado conforme a la regla. |
| F6 | API REST | 3 | 2 | Cumple parcialmente | Campos ajenos al esquema y uso de `mapOf`. |
| F7 | BD y catálogos | 3 | 2 | Cumple parcialmente | El catálogo se guarda en Room (`saveCourses`/`saveMinimumGrades`, :42-73), pero el CRUD vuelve a llamar `viewModel.fetchCatalog()` (`TrainCrudActivity.kt:124`), que consulta la API otra vez. |
| F8 | Validaciones | 3 | 2 | Cumple parcialmente | Valida campos y cursos; nota 0-100 parcialmente. |
| F9 | Consistencia | 2 | 1 | Cumple parcialmente | El ciclo multi-registro puede dejar guardados parciales sin reversión. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | `TrainListAdapter` y `train_item_list.xml` duplican el adaptador base. |
| B2 | Hardcoding | 1 | 0 | No cumple | 14 literales. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo `train_` en ids (parcial); sin archivos restringidos. |
| | **Total** | **50** | **29 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 18/25 · B: 3/5 |

**Puntos confirmados:** 29 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 29–39/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Regla de duplicado correcta.

**Inconsistencias y recomendaciones:**
- Eliminar el adaptador duplicado.
- En el CRUD leer de `catalogDao` sin volver a llamar a la API.
- Usar un DTO conforme al esquema; manejar los fallos parciales en el guardado múltiple.

**Análisis de uso de IA** *(no afecta la calificación)*

- Estructura muy similar a la de Recru (Stacy): `mapOf`, `MutableStateFlow`, logs `*_ERROR`. Indicio de una fuente común.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Qué pasa si falla el tercer curso de cinco en el guardado múltiple?
2. ¿Por qué creó `TrainListAdapter`?
3. ¿Qué campos del cuerpo no existen en Swagger?
4. *Ejercicio práctico:* leer el catálogo desde Room en el CRUD.

---

### 19. Servicio de correo — `notif_` — Gerson

- **Branch:** `origin/gerson` (nombre asignado en el enunciado: `gerson`) · **Commit evaluado:** `9bd9afe` · 1 commit
- **Documentación/evidencias del estudiante:** `README-Examen-ll.md` y 23 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 1 | Cumple parcialmente | `NotifRepository.kt:47-57`: `createdBy` de la sesión ✓, pero al crear asigna `recordId = item.id` (:53) y la validación de duplicado bloquea altas legítimas. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | Lista desde la API; `getById()` (:24) usa `findByKey(cédula)`. |
| F3 | Actualizar | 3 | 1 | Cumple parcialmente | `findByKey` por cédula: con varias notificaciones de una persona puede editar otra. |
| F4 | Eliminar | 3 | 1 | Cumple parcialmente | `delete()` (:59-64) resuelve el `recordId` por cédula → puede eliminar otro registro. |
| F5 | Duplicados | 2 | 0 | No cumple | **Regla incorrecta:** bloquea cualquier segunda notificación de la misma cédula; la regla de la API es "dos no leídas con el mismo título" (NOTIFICATION_ALREADY_PENDING). |
| F6 | API REST | 3 | 2 | Cumple parcialmente | Endpoints correctos; identificación débil. |
| F7 | BD y catálogos | 3 | 3 | Cumple | Prioridades guardadas en Room y usadas en el formulario. |
| F8 | Validaciones | 3 | 1 | Cumple parcialmente | `NotifValidator` no valida mensaje de 10 a 500 caracteres. |
| F9 | Consistencia | 2 | 1 | Cumple parcialmente | Riesgo de operar sobre el registro equivocado. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | `NotifValidator` con mensajes `const` codificados. |
| B2 | Hardcoding | 1 | 0 | No cumple | Mensajes codificados. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **23 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 12/25 · B: 3/5 |

**Puntos confirmados:** 23 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 23–33/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Catálogo correctamente persistido; documentación extensa.

**Inconsistencias y recomendaciones:**
- Pasar el `recordId` desde la lista y operar con él.
- Implementar la regla de duplicado de Swagger (título + no leída).
- Validar la longitud del mensaje.

**Análisis de uso de IA** *(no afecta la calificación)*

- Sin indicios fuertes.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. Una persona recibe dos notificaciones distintas: ¿qué pasa con su validación?
2. ¿Qué hace `findByKey` y qué riesgo tiene?
3. ¿Qué longitud debe tener el mensaje según Swagger?
4. *Ejercicio práctico:* corregir la regla de duplicado.

---

### 20. Contribution dashboard — `dash_` — Marcos

- **Branch:** `origin/devMarcos` (nombre asignado en el enunciado: `marcos`) · **Commit evaluado:** `e10c0cc` · 1 commit
- **Documentación/evidencias del estudiante:** Sin documentación ni capturas.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 1 | Cumple parcialmente | `DashRepository.kt:46-67`: `createdBy` de la sesión (:48-58), pero mantiene el *fallback* local (`upsert`, `return true` en :62-67) y genera un `recordId` UUID local. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | `syncList()` a Room; `getById()` (:17) desde el DAO. |
| F3 | Actualizar | 3 | 1 | Cumple parcialmente | El clic de la lista envía preferentemente la cédula → `PUT /{cédula}` → 404 → solo local. |
| F4 | Eliminar | 3 | 1 | Cumple parcialmente | `doDelete()` (`DashCrudActivity.kt:169-175`) con `targetId` = cédula; `DashRepository.kt:70-76` borra localmente siempre. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | Regla correcta (id + mes + año, `DashCrudActivity.kt:137`), pero solo sobre la caché local. |
| F6 | API REST | 3 | 1 | Cumple parcialmente | Identificador incorrecto y errores enmascarados. |
| F7 | BD y catálogos | 3 | 2 | Cumple parcialmente | Catálogo en Room, pero la Activity accede a `AppDatabase`/`dashCatalogDao` directamente (:74). |
| F8 | Validaciones | 3 | 2 | Cumple parcialmente | Año fiscal activo precargado (:74-78); no se valida que el año coincida (por defecto 2025, :116). |
| F9 | Consistencia | 2 | 0 | No cumple | Los UUID locales y el *fallback* generan divergencias. |
| B1 | Orientación a objetos | 2 | 0 | No cumple | Violación de capas: la Activity consulta la BD directamente. |
| B2 | Hardcoding | 1 | 0 | No cumple | "Año Fiscal Activo:" (:76) y 2025 (:116) codificados. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo `dash_` en ids nuevos; sin archivos restringidos. |
| | **Total** | **50** | **21 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 11/25 · B: 2/5 |

**Puntos confirmados:** 21 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 21–31/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Regla de duplicado bien interpretada.

**Inconsistencias y recomendaciones:**
- No generar `recordId` localmente: lo asigna el servidor.
- Pasar el `recordId` desde la lista; eliminar el *fallback*.
- Exponer el año fiscal mediante el ViewModel y validar `year == activeYear`.

**Análisis de uso de IA** *(no afecta la calificación)*

- Sin indicios fuertes.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Quién debe generar el `recordId`?
2. ¿Por qué la Activity usa `AppDatabase` directamente?
3. ¿Qué ocurre si el usuario escribe 2024 en el año?
4. *Ejercicio práctico:* mover el acceso al año fiscal al ViewModel.

---

### 21. Seguro — `payen_` — Abdiel

- **Branch:** `origin/abdiel` (nombre asignado en el enunciado: `abdiel`) · **Commit evaluado:** `af0c261` · 1 commit
- **Documentación/evidencias del estudiante:** `Errores.md` (137 líneas) y 7 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 2 | Cumple parcialmente | `PayenRepository.kt:36-45`: sesión obligatoria, POST a la API y `upsert` local solo si tuvo éxito; 409 genérico. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | `syncList()` (`upsertAll`); `getById()` (:16) desde el DAO. |
| F3 | Actualizar | 3 | 2 | Cumple parcialmente | PUT correcto; precarga desde el DAO. |
| F4 | Eliminar | 3 | 3 | Cumple | `delete()` (:50-55) borra localmente solo tras el éxito de la API; el clic envía el `recordId`. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | POLICY_NUMBER_DUPLICATE no se valida; mensaje genérico. |
| F6 | API REST | 3 | 3 | Cumple | Contrato correcto. |
| F7 | BD y catálogos | 3 | 3 | Cumple | Aseguradoras en Room y spinner desde Room. |
| F8 | Validaciones | 3 | 3 | Cumple | Campos obligatorios, montos finitos > 0 (:103), prima < cobertura y mínimos del catálogo. |
| F9 | Consistencia | 2 | 1 | Cumple parcialmente | `upsertAll` no elimina los registros obsoletos. |
| B1 | Orientación a objetos | 2 | 2 | Cumple | Responsabilidades adecuadas. |
| B2 | Hardcoding | 1 | 0 | No cumple | 2 literales. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **32 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 20/25 · B: 4/5 |

**Puntos confirmados:** 32 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 32–42/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Validaciones de negocio con el catálogo.

**Inconsistencias y recomendaciones:**
- `getById` vía API; eliminar el uso del DAO en registros o limpiar los obsoletos.
- Mapear el 409.

**Análisis de uso de IA** *(no afecta la calificación)*

- Sin indicios fuertes; documentación de errores detallada.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Cómo valida prima < cobertura y los mínimos del catálogo?
2. ¿Qué pasa en Room si se elimina una póliza desde otro dispositivo?
3. ¿Qué responde la API ante un número de póliza duplicado?
4. *Ejercicio práctico:* mostrar el mensaje de error de la API en el 409.

---

### 22. Gestión de campañas de marketing — `mark_` — Juan

- **Branch:** `origin/juan` (nombre asignado en el enunciado: `juan`) · **Commit evaluado:** `4315616` · 2 commits
- **Documentación/evidencias del estudiante:** `Documentacion.md` y 4 imágenes.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 1 | Cumple parcialmente | `MarkRepository.kt:52-72`: si la API rechaza, igual ejecuta `dao.upsert(payload)` (:67); ante una excepción hace `upsert` local (:72); respaldo `createdBy = "USR-001"`. |
| F2 | Consultar | 3 | 2 | Cumple parcialmente | `syncList()` a Room; `getById()` (:22) desde el DAO. |
| F3 | Actualizar | 3 | 1 | Cumple parcialmente | Mismo patrón de persistencia ante rechazo. |
| F4 | Eliminar | 3 | 1 | Cumple parcialmente | `delete()` (:77-89) borra localmente ante una excepción. |
| F5 | Duplicados | 2 | 1 | Cumple parcialmente | Regla demasiado amplia: mismo nombre en cualquier canal o fecha (la API exige nombre + canal + fechas traslapadas). |
| F6 | API REST | 3 | 2 | Cumple parcialmente | Endpoints correctos; respuestas mal interpretadas. |
| F7 | BD y catálogos | 3 | 3 | Cumple | Límite de presupuesto por canal leído de Room. |
| F8 | Validaciones | 3 | 3 | Cumple | Presupuesto ≤ límite del canal; fin > inicio. |
| F9 | Consistencia | 2 | 0 | No cumple | Persistencia local tras un rechazo: divergencia comprobable. |
| B1 | Orientación a objetos | 2 | 1 | Cumple parcialmente | El ViewModel accede a `catalogDao` y contiene mensajes de validación. |
| B2 | Hardcoding | 1 | 0 | No cumple | Textos de validación codificados en el ViewModel. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo correcto; sin archivos restringidos. |
| | **Total** | **50** | **25 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 14/25 · B: 3/5 |

**Puntos confirmados:** 25 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 25–35/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- Validaciones de negocio con el catálogo.

**Inconsistencias y recomendaciones:**
- Eliminar el `upsert` tras un rechazo y en el `catch`.
- Ajustar la regla de duplicado (nombre + canal + traslape de fechas).
- Eliminar `USR-001`.

**Análisis de uso de IA** *(no afecta la calificación)*

- Sin indicios fuertes.
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. ¿Por qué guarda localmente cuando la API rechaza?
2. Defina el traslape de fechas para dos campañas.
3. ¿Qué capa debería contener los mensajes de validación?
4. *Ejercicio práctico:* corregir la regla de duplicado.

---

### 23. Control de pólizas de seguro empresarial — `ens_` — Wagner

- **Branch:** `origin/Wagner` (nombre asignado en el enunciado: `wagner`) · **Commit evaluado:** `73f7274` · 1 commit
- **Documentación/evidencias del estudiante:** Sin documentación ni capturas.

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (puntaje fijado por instrucción docente) | Asignado 5/5 por instrucción del docente; no se ejecutó `assembleDebug` en esta revisión. |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Asignado 3/5 = "problemas menores" por instrucción del docente; no se ejecutó ADB. |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución en emulador ni capturas reproducidas por el evaluador. Pendiente de prueba. |
| E4 | Estabilidad | 5 | NV | No verificable | Sin Logcat ni pruebas de interacción. Pendiente de prueba. |
| F1 | Crear | 3 | 3 | Cumple | `EnsRepository.kt:64-78`: `createdBy` de la sesión (:72), DTO tipado y `readError` con detalle de VALIDATION_ERROR. |
| F2 | Consultar | 3 | 3 | Cumple | Lista desde la API; `getById()` (:24) por `/{recordId}`. |
| F3 | Actualizar | 3 | 3 | Cumple | PUT por `recordId`. |
| F4 | Eliminar | 3 | 3 | Cumple | `doDelete()` (`EnsCrudActivity.kt:204-212`) por `recordId`. |
| F5 | Duplicados | 2 | 2 | Cumple | `isPolicyNumDuplicated` mediante el filtro `?policyNum=` de la API (regla del escenario). |
| F6 | API REST | 3 | 3 | Cumple | Uso de parámetros de consulta conforme a Swagger. |
| F7 | BD y catálogos | 3 | 3 | Cumple | Catálogos en Room; formulario desde Room. |
| F8 | Validaciones | 3 | 2 | Cumple parcialmente | Vencimiento > inicio (`EnsCrudActivity.kt:165`) ✓; la prima solo se valida > 0 (:153), no ≥ mínimo del catálogo. |
| F9 | Consistencia | 2 | 2 | Cumple | La API es la fuente única. |
| B1 | Orientación a objetos | 2 | 2 | Cumple | Repositorio sin DAO; modificó `RepositoryFactory` solo en su línea. |
| B2 | Hardcoding | 1 | 0 | No cumple | Constantes de mensajes en `companion object` y 6 literales en el CRUD. |
| B3 | Inglés | 1 | 1 | Cumple | Nombres en inglés. |
| B4 | Prefijos y restricciones | 1 | 1 | Cumple | Prefijo `ens_` en ids; sin archivos restringidos. |
| | **Total** | **50** | **36 + NV** | | E1+E2: 8/10 (E3/E4 pendientes) · F: 24/25 · B: 4/5 |

**Puntos confirmados:** 36 de 40 verificados · **Pendientes (NV):** E3 y E4 (10) · **Rango posible:** 36–46/50 · **Nota final:** provisional (no se calcula: hay indicadores NV).

**Fortalezas:**
- La implementación más fiel a Swagger del grupo (filtros de consulta, errores detallados).

**Inconsistencias y recomendaciones:**
- Validar la prima mínima con el catálogo.
- Mover los mensajes a recursos.

**Análisis de uso de IA** *(no afecta la calificación)*

- Calidad homogénea y alta en un solo commit, sin documentación: requiere defensa oral para confirmar el dominio del código (indicio, no prueba).
- **Porcentaje estimado de uso de IA:** *No determinable de forma confiable.* El código no conserva trazabilidad verificable (no hay historial de *prompts*, declaración de uso ni commits evolutivos suficientes). Porcentaje declarado por el estudiante: N/D.
- **Explicaciones alternativas:** uso de plantillas del curso, colaboración entre compañeros, experiencia previa o documentación oficial.

**Preguntas de verificación (defensa):**
1. Explique `readError`: ¿cómo extrae los campos de VALIDATION_ERROR?
2. ¿Qué hace el parámetro `?policyNum=` y dónde está documentado?
3. ¿Por qué modificó `RepositoryFactory`?
4. *Ejercicio práctico:* validar la prima mínima desde Room.

---

### 24. Registro de autonomía por carga — `veh_` — Estudiante no especificado

- **Branch:** no existe ningún branch remoto con cambios del prefijo `veh_`; el enunciado indica **"No especificado"** como responsable.
- **Estado del código:** idéntico al proyecto base (ViewModel con `lateinit` sin inicializar, ApiService sin anotaciones, repositorio con *fallback* local).

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (fijado por instrucción docente) | Instrucción del docente |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Instrucción del docente |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución. Estáticamente, el `lateinit` del ViewModel base provocaría un *crash* al abrir la lista |
| E4 | Estabilidad | 5 | NV | No verificable | Sin ejecución |
| F1 | Crear | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F2 | Consultar | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F3 | Actualizar | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F4 | Eliminar | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F5 | Duplicados | 2 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F6 | API REST | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F7 | BD y catálogos | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F8 | Validaciones | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F9 | Consistencia | 2 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B1 | Orientación a objetos | 2 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B2 | Hardcoding | 1 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B3 | Inglés | 1 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B4 | Prefijos y restricciones | 1 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| | **Total** | **50** | **8 + NV** | | Pendiente de confirmar asignación |

**Análisis de uso de IA:** no aplica (sin código entregado). **Acción sugerida:** confirmar si el módulo fue asignado a algún estudiante; si lo fue, registrar la no entrega.

---

### 25. Control de órdenes de producción — `prod_` — Estudiante no especificado

- **Branch:** no existe ningún branch remoto con cambios del prefijo `prod_`; el enunciado indica **"No especificado"** como responsable.
- **Estado del código:** idéntico al proyecto base (ViewModel con `lateinit` sin inicializar, ApiService sin anotaciones, repositorio con *fallback* local).

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (fijado por instrucción docente) | Instrucción del docente |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Instrucción del docente |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución. Estáticamente, el `lateinit` del ViewModel base provocaría un *crash* al abrir la lista |
| E4 | Estabilidad | 5 | NV | No verificable | Sin ejecución |
| F1 | Crear | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F2 | Consultar | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F3 | Actualizar | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F4 | Eliminar | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F5 | Duplicados | 2 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F6 | API REST | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F7 | BD y catálogos | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F8 | Validaciones | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F9 | Consistencia | 2 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B1 | Orientación a objetos | 2 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B2 | Hardcoding | 1 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B3 | Inglés | 1 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B4 | Prefijos y restricciones | 1 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| | **Total** | **50** | **8 + NV** | | Pendiente de confirmar asignación |

**Análisis de uso de IA:** no aplica (sin código entregado). **Acción sugerida:** confirmar si el módulo fue asignado a algún estudiante; si lo fue, registrar la no entrega.

---

### 26. Monitoreo de calidad del agua — `wat_` — Estudiante no especificado

- **Branch:** no existe ningún branch remoto con cambios del prefijo `wat_`; el enunciado indica **"No especificado"** como responsable.
- **Estado del código:** idéntico al proyecto base (ViewModel con `lateinit` sin inicializar, ApiService sin anotaciones, repositorio con *fallback* local).

| ID | Criterio | Máx. | Obtenido | Estado | Evidencia |
|---|---|---:|---:|---|---|
| E1 | Compilación | 5 | 5 | Cumple (fijado por instrucción docente) | Instrucción del docente |
| E2 | Instalación | 5 | 3 | Cumple parcialmente (fijado por instrucción docente) | Instrucción del docente |
| E3 | Apertura de pantalla | 5 | NV | No verificable | Sin ejecución. Estáticamente, el `lateinit` del ViewModel base provocaría un *crash* al abrir la lista |
| E4 | Estabilidad | 5 | NV | No verificable | Sin ejecución |
| F1 | Crear | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F2 | Consultar | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F3 | Actualizar | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F4 | Eliminar | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F5 | Duplicados | 2 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F6 | API REST | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F7 | BD y catálogos | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F8 | Validaciones | 3 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| F9 | Consistencia | 2 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B1 | Orientación a objetos | 2 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B2 | Hardcoding | 1 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B3 | Inglés | 1 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| B4 | Prefijos y restricciones | 1 | NV | No verificable | Sin entrega ni responsable asignado; si se confirma la asignación, corresponde "No cumple" (0) por ausencia de implementación |
| | **Total** | **50** | **8 + NV** | | Pendiente de confirmar asignación |

**Análisis de uso de IA:** no aplica (sin código entregado). **Acción sugerida:** confirmar si el módulo fue asignado a algún estudiante; si lo fue, registrar la no entrega.

---

## 5. Matriz consolidada (26 módulos)

E1 = 5 y E2 = 3 por instrucción docente; E3 y E4 = NV en todos. "Confirmado" = E1 + E2 + F + B sobre 40 verificados.

| N.º | Módulo | Prefijo | Estudiante | Branch | E1 | E2 | E3 | E4 | F1 | F2 | F3 | F4 | F5 | F6 | F7 | F8 | F9 | B1 | B2 | B3 | B4 | F (25) | B (5) | Confirmado | Rango /50 | Estado |
|---:|---|---|---|---|---:|---:|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---|---|
| 1 | Citas | `app_` | Vernon | `Vernon` | 5 | 3 | NV | NV | 1 | 2 | 1 | 1 | 0 | 1 | 2 | 2 | 0 | 0 | 1 | 1 | 0 | 10 | 2 | 20 | 20–30 | Provisional |
| 2 | Control de vacunación | `vac_` | Justin | `DevJustin` | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 2 | 3 | 3 | 2 | 2 | 1 | 1 | 1 | 1 | 24 | 4 | 36 | 36–46 | Provisional |
| 3 | Control renovación de licencia | `lic_` | Eliana | `eliana` | 5 | 3 | NV | NV | 2 | 2 | 2 | 2 | 1 | 2 | 1 | 1 | 1 | 1 | 0 | 1 | 1 | 14 | 3 | 25 | 25–35 | Provisional |
| 4 | Control enfermería | `med_` | Luis Díaz | `med_luis-diaz` | 5 | 3 | NV | NV | 2 | 2 | 2 | 3 | 1 | 3 | 3 | 3 | 2 | 1 | 0 | 1 | 1 | 21 | 3 | 32 | 32–42 | Provisional |
| 5 | Gestión de clientes | `cli_` | Minor | `minor` | 5 | 3 | NV | NV | 1 | 2 | 1 | 1 | 1 | 1 | 2 | 2 | 0 | 1 | 0 | 1 | 1 | 11 | 3 | 22 | 22–32 | Provisional |
| 6 | Registro Vuelos | `fli_` | Julian | `devJulian` | 5 | 3 | NV | NV | 0 | 1 | 0 | 0 | 0 | 0 | 0 | 1 | 0 | 1 | 0 | 1 | 1 | 2 | 3 | 13 | 13–23 | Provisional |
| 7 | Alquileres | `rent_` | José | `devjose` | 5 | 3 | NV | NV | 1 | 2 | 1 | 1 | 0 | 1 | 1 | 1 | 0 | 1 | 0 | 1 | 1 | 8 | 3 | 19 | 19–29 | Provisional |
| 8 | Eventos | `eve_` | Daniel | `devDaniel` | 5 | 3 | NV | NV | 2 | 2 | 2 | 3 | 1 | 2 | 2 | 1 | 1 | 1 | 0 | 1 | 1 | 16 | 3 | 27 | 27–37 | Provisional |
| 9 | Farmacia | `pha_` | Ariana | `ariana` | 5 | 3 | NV | NV | 2 | 3 | 3 | 3 | 1 | 3 | 2 | 1 | 2 | 2 | 0 | 1 | 1 | 20 | 4 | 32 | 32–42 | Provisional |
| 10 | Reclutamiento | `recru_` | Stacy | `stacy` | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 2 | 2 | 3 | 2 | 2 | 1 | 0 | 1 | 1 | 23 | 3 | 34 | 34–44 | Provisional |
| 11 | Subasta | `bid_` | Derian | `derian` | 5 | 3 | NV | NV | 3 | 2 | 1 | 1 | 1 | 2 | 3 | 3 | 1 | 2 | 0 | 1 | 1 | 17 | 4 | 29 | 29–39 | Provisional |
| 12 | SINPE | `sin_` | Josué | `josue` | 5 | 3 | NV | NV | 2 | 3 | 3 | 3 | 1 | 3 | 3 | 2 | 2 | 2 | 0 | 1 | 1 | 22 | 4 | 34 | 34–44 | Provisional |
| 13 | Nómina | `pay_` | Clarence | `clarence` | 5 | 3 | NV | NV | 1 | 2 | 1 | 1 | 0 | 1 | 1 | 1 | 0 | 1 | 0 | 1 | 1 | 8 | 3 | 19 | 19–29 | Provisional |
| 14 | Inventario | `inv_` | Alison | `Alison` | 5 | 3 | NV | NV | 2 | 3 | 3 | 3 | 1 | 2 | 3 | 3 | 2 | 1 | 0 | 1 | 1 | 22 | 3 | 33 | 33–43 | Provisional |
| 15 | Naviera | `ship_` | Cristopher | `Cristopher` | 5 | 3 | NV | NV | 3 | 2 | 3 | 3 | 2 | 2 | 3 | 3 | 2 | 1 | 0 | 1 | 1 | 23 | 3 | 34 | 34–44 | Provisional |
| 16 | Biblioteca | `lib_` | Ana Rutth | `AnaRutth` | 5 | 3 | NV | NV | 2 | 2 | 1 | 1 | 1 | 2 | 1 | 2 | 1 | 1 | 0 | 1 | 1 | 13 | 3 | 24 | 24–34 | Provisional |
| 17 | Tipo de cambio | `exch_` | Angie | `devAngieSalas` | 5 | 3 | NV | NV | 3 | 2 | 2 | 3 | 2 | 3 | 3 | 3 | 2 | 2 | 0 | 1 | 0 | 23 | 3 | 34 | 34–44 | Provisional |
| 18 | Capacitación | `train_` | Siany | `Siany` | 5 | 3 | NV | NV | 2 | 2 | 2 | 3 | 2 | 2 | 2 | 2 | 1 | 1 | 0 | 1 | 1 | 18 | 3 | 29 | 29–39 | Provisional |
| 19 | Servicio de correo | `notif_` | Gerson | `gerson` | 5 | 3 | NV | NV | 1 | 2 | 1 | 1 | 0 | 2 | 3 | 1 | 1 | 1 | 0 | 1 | 1 | 12 | 3 | 23 | 23–33 | Provisional |
| 20 | Contribution dashboard | `dash_` | Marcos | `devMarcos` | 5 | 3 | NV | NV | 1 | 2 | 1 | 1 | 1 | 1 | 2 | 2 | 0 | 0 | 0 | 1 | 1 | 11 | 2 | 21 | 21–31 | Provisional |
| 21 | Seguro | `payen_` | Abdiel | `abdiel` | 5 | 3 | NV | NV | 2 | 2 | 2 | 3 | 1 | 3 | 3 | 3 | 1 | 2 | 0 | 1 | 1 | 20 | 4 | 32 | 32–42 | Provisional |
| 22 | Gestión de campañas de marketing | `mark_` | Juan | `juan` | 5 | 3 | NV | NV | 1 | 2 | 1 | 1 | 1 | 2 | 3 | 3 | 0 | 1 | 0 | 1 | 1 | 14 | 3 | 25 | 25–35 | Provisional |
| 23 | Control de pólizas de seguro empresarial | `ens_` | Wagner | `Wagner` | 5 | 3 | NV | NV | 3 | 3 | 3 | 3 | 2 | 3 | 3 | 2 | 2 | 2 | 0 | 1 | 1 | 24 | 4 | 36 | 36–46 | Provisional |
| 24 | Registro de autonomía por carga | `veh_` | No especificado | — | 5 | 3 | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | 8 | — | Sin entrega |
| 25 | Control de órdenes de producción | `prod_` | No especificado | — | 5 | 3 | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | 8 | — | Sin entrega |
| 26 | Monitoreo de calidad del agua | `wat_` | No especificado | — | 5 | 3 | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | NV | 8 | — | Sin entrega |

### 5.1. Resumen de cumplimiento de requisitos transversales

| Requisito del enunciado | Cumplen | Parcial | No cumplen |
|---|---|---|---|
| CRUD solo contra la API (sin *fallback* local) | Vac, Med, Eve, Pha, Recru, Bid, Sin, Inv, Ship, Lib, Exch, Train, Notif, Payen, Ens | Lic (consulta en DAO) | App, Cli, Fli, Rent, Pay, Dash, Mark |
| `createdBy` desde `UserSessionDao` | Vac, Lic, Med, Cli, Fli, Eve, Pha, Recru, Bid, Sin, Inv, Ship, Train, Notif, Dash, Payen, Ens | Lib (`USR-001`), Exch (`USR-022`), Mark (`USR-001`) como respaldo | App (no lo envía), Rent (no lo envía), Pay (`USR-001` fijo) |
| Update/Delete por `recordId` | Vac, Lic, Med, Eve (delete), Pha, Recru, Sin, Inv, Ship, Exch, Train, Payen, Mark, Ens, App | Notif (resuelve por cédula) | Cli (delete), Fli, Rent, Bid, Pay, Lib, Dash |
| Catálogo: API → Room → spinner del CRUD | Vac, Med, Recru, Bid, Sin, Inv, Ship, Exch, Notif, Payen, Mark, Ens | App, Cli, Eve, Pha, Pay, Lib, Train, Dash, Rent (solo territorio) | Lic, Fli |
| Clases duplicadas | — | — | App (entidades y sesión), Med (`MedListAdapter`), Train (`TrainListAdapter`) |
| Archivos restringidos intactos | 21 módulos | — | App, Exch |

### 5.2. Similitudes estructurales entre branches (solo indicio)

- **Vac, Recru, Train, Inv, Ship y Exch** comparten el mismo esqueleto: ViewModel que construye el repositorio con `AppDatabase.getInstance`, lista en `MutableStateFlow`, cuerpos `mapOf` o `JsonObject` y logs `*_ERROR`. Recru y Train son casi idénticos.
- **Bid y Ship:** mensajes de commit ("terminado:c" / "terminado:C") y README (`Mi-Readme.md` / `MI-README.md`) casi iguales.
- Estas coincidencias pueden deberse a IA, a colaboración o a una guía común; **no se aplicó ninguna deducción** por ellas. Se recomienda una defensa oral cruzada (pedir a cada estudiante que explique y modifique el código del otro patrón).

### 5.3. Pasos para cerrar la calificación

1. Compilar cada branch (`./gradlew assembleDebug`) e instalarlo en un emulador para confirmar E1 y E2 (hoy fijados por instrucción).
2. Abrir la lista y el CRUD de cada módulo con un usuario autenticado para calificar E3; ejecutar alta, edición y eliminación con Logcat activo para calificar E4.
3. Reprobar con la API real los defectos marcados como "probable" (por ejemplo, el update de Lib y el `services` de Cli).
4. Registrar los puntos de E3/E4 en la matriz y calcular la nota final /50.

## 6. Calificaciones por estudiante y uso de IA

Notas provisionales tomadas de la matriz de la sección 5: E3 y E4 (10 puntos) siguen pendientes de prueba en emulador.

| N.º | Estudiante | Módulo | Prefijo | Ejecución E1+E2 (máx. 10) | Funcionalidad F (máx. 25) | Buenas prácticas B (máx. 5) | Puntos confirmados (de 40) | Nota mínima posible (/50) | Nota máxima posible (/50) | ¿Uso de IA demostrado? | Porcentaje de uso de IA | Indicios observados (no son prueba) |
|---:|---|---|---|---:|---:|---:|---:|---:|---:|---|---|---|
| 1 | Vernon | Citas | `app_` | 8 | 10 | 2 | **20** | 20 | 30 | No demostrado | No determinable | Frase con forma de prompt en observaciones.txt; 157 archivos en un solo commit; archivos .old y _new sobrantes |
| 2 | Justin | Control de vacunación | `vac_` | 8 | 24 | 4 | **36** | 36 | 46 | No demostrado | No determinable | Comentarios KDoc uniformes; estructura común con otros branches; un solo commit |
| 3 | Eliana | Control renovación de licencia | `lic_` | 8 | 14 | 3 | **25** | 25 | 35 | No demostrado | No determinable | Logs y literales en inglés mezclados con interfaz en español; un solo commit |
| 4 | Luis Díaz | Control enfermería | `med_` | 8 | 21 | 3 | **32** | 32 | 42 | No demostrado | No determinable | Patrones genéricos (safeCall, MedValidator); la depuración documentada reduce la sospecha |
| 5 | Minor | Gestión de clientes | `cli_` | 8 | 11 | 3 | **22** | 22 | 32 | No demostrado | No determinable | Sin indicios fuertes |
| 6 | Julian | Registro Vuelos | `fli_` | 8 | 2 | 3 | **13** | 13 | 23 | No demostrado | No determinable | Sin indicios de generación automática |
| 7 | José | Alquileres | `rent_` | 8 | 8 | 3 | **19** | 19 | 29 | No demostrado | No determinable | Sin patrones de generación automática |
| 8 | Daniel | Eventos | `eve_` | 8 | 16 | 3 | **27** | 27 | 37 | No demostrado | No determinable | Sin indicios fuertes; documenta errores reales |
| 9 | Ariana | Farmacia | `pha_` | 8 | 20 | 4 | **32** | 32 | 42 | No demostrado | No determinable | Indicio débil: un solo commit y estructura común con otros módulos |
| 10 | Stacy | Reclutamiento | `recru_` | 8 | 23 | 3 | **34** | 34 | 44 | No demostrado | No determinable | Estructura casi idéntica a la de Train (Siany) |
| 11 | Derian | Subasta | `bid_` | 8 | 17 | 4 | **29** | 29 | 39 | No demostrado | No determinable | Commit y README casi idénticos a los de Cristopher; funciones auxiliares con prefijo uniforme |
| 12 | Josué | SINPE | `sin_` | 8 | 22 | 4 | **34** | 34 | 44 | No demostrado | No determinable | Patrón no concluyente: implementación compacta en un solo commit |
| 13 | Clarence | Nómina | `pay_` | 8 | 8 | 3 | **19** | 19 | 29 | No demostrado | No determinable | Sin indicios fuertes |
| 14 | Alison | Inventario | `inv_` | 8 | 22 | 3 | **33** | 33 | 43 | No demostrado | No determinable | Indicio moderado no concluyente: documentación extensa y uniforme; estructura común |
| 15 | Cristopher | Naviera | `ship_` | 8 | 23 | 3 | **34** | 34 | 44 | No demostrado | No determinable | Commits y README casi idénticos a los de Derian; estructura común con otros branches |
| 16 | Ana Rutth | Biblioteca | `lib_` | 8 | 13 | 3 | **24** | 24 | 34 | No demostrado | No determinable | Sin indicios fuertes |
| 17 | Angie | Tipo de cambio | `exch_` | 8 | 23 | 3 | **34** | 34 | 44 | No demostrado | No determinable | 19 commits en 15 minutos con archivos ya terminados; arquitectura superior al promedio |
| 18 | Siany | Capacitación | `train_` | 8 | 18 | 3 | **29** | 29 | 39 | No demostrado | No determinable | Estructura muy similar a la de Recru (Stacy) |
| 19 | Gerson | Servicio de correo | `notif_` | 8 | 12 | 3 | **23** | 23 | 33 | No demostrado | No determinable | Sin indicios fuertes |
| 20 | Marcos | Contribution dashboard | `dash_` | 8 | 11 | 2 | **21** | 21 | 31 | No demostrado | No determinable | Sin indicios fuertes |
| 21 | Abdiel | Seguro | `payen_` | 8 | 20 | 4 | **32** | 32 | 42 | No demostrado | No determinable | Sin indicios fuertes; documentación de errores detallada |
| 22 | Juan | Gestión de campañas de marketing | `mark_` | 8 | 14 | 3 | **25** | 25 | 35 | No demostrado | No determinable | Sin indicios fuertes |
| 23 | Wagner | Control de pólizas de seguro empresarial | `ens_` | 8 | 24 | 4 | **36** | 36 | 46 | No demostrado | No determinable | Calidad alta y homogénea en un solo commit, sin documentación |

- **¿Uso de IA demostrado?** "No demostrado" significa que no hay prueba verificable (declaración del estudiante, historial de *prompts* o marcas de una herramienta). No equivale a afirmar que no se usó IA.
- **Porcentaje de uso de IA:** no puede calcularse de forma confiable a partir del código y ningún estudiante declaró un porcentaje (ver `analisis_uso_ia_proyecto_android.md`, secciones 1 y 5). Puede completarse si el estudiante lo declara.
- Los indicios sirven para orientar la defensa oral y **no afectan la calificación**.
- Los módulos 24 (`veh_`), 25 (`prod_`) y 26 (`wat_`) no se incluyen porque no tienen estudiante asignado ni entrega.
