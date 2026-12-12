# EVIDENCIA - Módulo Pay (Planilla)

## 1. Análisis de Errores Encontrados y Solución

### Error en `PayViewModel`:
- **Problema**: Al inicializar `PayViewModel` mediante `by viewModels()`, se producía un error inesperado (`UninitializedPropertyAccessException`) porque la propiedad `repository` estaba declarada como `lateinit var repository: IBaseRepository<PayEntity>`, pero nunca era inicializada antes de que la propiedad `itemsFlow` intentara acceder a `repository.getAllFlow()`.
- **Causa Raíz**: Uso de `lateinit var` sin inicialización previa en el bloque de inicialización de la propiedad `itemsFlow`.
- **Solución Aplicada**: Se reemplazó `lateinit var repository` por una inicialización directa utilizando `RepositoryFactory.getPayRepository(application)`:
  ```kotlin
  private val repository: IBaseRepository<PayEntity> = RepositoryFactory.getPayRepository(application)
  ```
- **Nota sobre el import**: El usuario sospechaba del import `cr.ac.utn.examenI.data.local.*`, pero este import es correcto y necesario para acceder a entidades y DAOs de Room; el verdadero error era la falta de inicialización de la propiedad `repository` en el ViewModel.
- **![PayViewModel](img/img.png)**
---

## 2. Cambios Implementados en el Módulo `Pay`
- **Modelo de Dominio (`PayModel`)**: Actualizado para incluir campos específicos de planilla (`position`, `grossSalary`, `extraHours`, `deductions`, `netSalary`, `createdBy`).
- **Entidad Room (`PayEntity`)**: Configurada para mapear correctamente con la tabla local `tbl_payroll` y sincronizar con la API REST.
- **Catálogos Room (`PayCatalogDao`, `PayCatalogEntities`)**: Implementado el DAO y las entidades de catálogo (`tbl_puestos`, `tbl_porcentajes_ley`) para almacenar localmente los datos de catálogo obtenidos desde el endpoint `GET /api/payroll/catalog`.
- **Repositorio (`PayRepository`)**: Actualizado para consultar el catálogo vía API REST, guardarlo en la base de datos local y proveer funcionalidad de recuperación y persistencia offline-first.
- **Interfaz y Actividades (`PayCrudActivity`, `PayListActivity`, `activity_pay_crud.xml`)**:
  - Incorporación del Spinner (`spnPosition`) para selección de puestos basados en los datos del catálogo local.
  - Campos de entrada para Salario Bruto y Horas Extra.
  - Conexión completa con operaciones CRUD e interacciones de flujo reactivo (`Flow`).
- **![PayModel](img/img_1.png)**
- **![PayEntitty](img/img_2.png)**
- **![PayCatalogoDao](img/img_3.png)**
- **![PayRepository](img/img_4.png)**
- **![PayCrudActivity](img/img_5.png), ![2](img/img_6.png), ![3](img/img_7.png)**
- **![PayListActivity](img/img_8.png)**
---

## 3. Buenas Prácticas Aplicadas
- **Arquitectura Offline-First & Patrón Repository**: Separación limpia entre fuentes de datos remotas (API) y locales (Room DB).
- **Programación Asíncrona**: Uso de Kotlin Coroutines y Flow para operaciones en segundo plano y actualización reactiva de la interfaz.
- **Principio de Responsabilidad Única**: Delegación de la creación de repositorios mediante `RepositoryFactory`.
- **Código en Inglés**: Clases, métodos, variables y comentarios implementados en inglés siguiendo los estándares del proyecto.
- **Restricción de Módulos**: Modificaciones limitadas estrictamente al prefijo `pay` / `Pay` sin afectar otros módulos o archivos protegidos (`Manifest`, `MainActivity`, `Login`, `Util`, etc.).
