# Examen 2 - Minor Godoy
## Modulo de Clientes


---

## Implementado

1. El archivo `CliApiService` no tenía las rutas de la API ni las anotaciones (`@GET`, `@POST`, etc.) requeridas. Por lo que fueron agregadas para que pueda consumir la API.

   ![alt text](images/cambio1)

   ![alt text](images/cambio1R)

2. Se implementó el query y el `@Upsert` para guardar y leer el catálogo de servicios en Room. Antes se encontraba vacío, por lo que no hacía nada y nada se guardaba en Room.
   
   ![alt text](images/cambio2)

   ![alt text](images/cambio2R)

3. En el archivo `CliDao` fue agregada la consulta `getByCorporateId` para poder validar cédulas jurídicas duplicadas.
   
   ![alt text](images/cambio3)

4. En `CliRepository` fue agregado `isCorporateIdDuplicated` para validar que la cédula jurídica no se repita.
   
   ![alt text](images/cambio4)

5. En el archivo `CliViewModel` fue agregado `isCorporateIdDuplicated` como método de validación para usar posteriormente en `CliCrudActivity`.
   
   ![alt text](images/cambio5)

6. En `CliCrudActivity` se hicieron varios cambios, entre ellos que ahora se cargan provincias desde Room y se filtran en cascada los cantones y distritos según la selección.
   
   ![alt text](images/Cambio6)

7. En `CliCrudActivity` también se agregó que, al editar un cliente existente, se selecciona automáticamente la provincia/cantón/distrito guardados.
   
   ![alt text](images/cambio7)
   
   ![alt text](images/cambio7.2)

8. En `CliCrudActivity` se aplicaron validaciones en `doSave()` para: cédula jurídica de 10 dígitos, provincia/cantón/distrito obligatorios, al menos un servicio seleccionado, y verificación de cédula jurídica duplicada antes de guardar.
   
   ![alt text](images/cambio8)

9. Se cambiaron los `EditText` en el layout `activity_cli_crud` a dropdownlist (`Spinner`) para los campos de Provincia, Cantón y Distrito.

   ![alt text](images/cambio9)

---

## Errores encontrados / Soluciones

1. El `CliViewModel.itemsFlow` usaba `repository` (`lateinit var`) y nunca se inicializaba. Se solucionó inicializando `repository` usando `RepositoryFactory` para que exista un valor desde el principio.
   
   ![alt text](images/error1)
   
   ![alt text](images/error1R)

2. `fetchCatalog()` en el archivo `CliRepository` no guardaba lo recibido por la API en Room. Para solucionarlo se agregó la conversión de la respuesta del API a `CliServiceCatalogEntity` y se llama a `catalogDao.upsertServices` para que los datos persistan en Room.
   
   ![alt text](images/error2)
   
   ![alt text](images/error2R)

3. En el archivo `CliRepository` el campo `createdBy` nunca se asignaba, quedaba vacío. Se cambió para que `CliRepository.save` consulte la sesión antes de enviar a la API y recupere el `userId`.
   
   ![alt text](images/error3)

   ![alt text](images/error3R)
   
   ![alt text](images/error3R2)

---

## Funcionalidad

1. Base de Datos Cargada:
   
   ![alt text](images/funcion1)

2. Crear Cliente:
   
   ![alt text](images/funcion2.1)
   
   ![alt text](images/funcion2.2)

3. Cliente modificado:
   
   ![alt text](images/funcion3)

4. DropdownList (ejemplo):
   
   ![alt text](images/funcion-dropdown)