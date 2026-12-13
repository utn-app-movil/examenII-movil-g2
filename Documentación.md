# Documentación de Errores y Soluciones

**Autor:** Luis Ángel Díaz Mora

---

## 🛠️ Registro de Incidencias

### 1. Error al iniciar el módulo (Cierre inesperado de la aplicación)
* **Descripción (`Error_01`):** Al intentar iniciar el módulo en la aplicación, esta se cierra inesperadamente (*"Examen 1 keeps stopping"*). Esto ocurría porque la propiedad `repository` estaba declarada como `lateinit var` y se intentaba acceder a ella antes de su inicialización al definir `itemsFlow`.
* **Archivo afectado:** `MedViewModel.kt`
* **Solución:** Se modificó el constructor de `MedViewModel` para recibir e inicializar el repositorio directamente como `private val repository: MedRepository`, garantizando que siempre esté disponible antes de declarar e inicializar `itemsFlow`.

![Error_01](images/Error_01.png)

---

### 2. Importación incorrecta de extensión `toDomain`
* **Descripción (`Error_02`):** Error de compilación debido a una referencia de importación no resuelta o innecesaria (`import cr.ac.utn.examenI.data.local.entities.toDomain`).
* **Archivo afectado:** `MedViewModel.kt`
* **Solución:** Eliminar la línea de importación incorrecta de `toDomain` dentro de la clase.

![Error_02](images/Error_02.png)
---

### 3. Referencias a recursos de texto (`R.string`) inexistentes
* **Descripción (`Error_03`):** Errores de referencia no resuelta (`Unresolved reference 'med_error_id'`) al intentar asignar identificadores de recursos `R.string.med_error_*` dentro del mapa de errores de validación, mezclando tipos `Int` y `String`.
* **Archivo afectado:** `MedValidator.kt`
* **Solución:** Se cambió el tipo de retorno de la función `validate(model: MedModel)` de `Map<MedField, Int>` a `Map<MedField, String>` para devolver directamente los mensajes de error en formato de texto.

![Error_03](images/Error_03.png)