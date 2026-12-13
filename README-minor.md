# Examen 2 - Minor Godoy
## Modulo de Clientes


## Implementado

1.El archivo `CliApiService` no tenía las rutas de la API ni las anotaciones (`@GET`, `@POST`, etc.) requeridas. Por lo que fueron agregadas para que pueda consumir la API.

![alt text](images/cambio1.png)

![alt text](images/cambio1R.png)

2.Se implementó el query y el `@Upsert` para guardar y leer el catálogo de servicios en Room. Antes se encontraba vacío, por lo que no hacía nada y nada se guardaba en Room.
   
![alt text](images/cambio2.png)

![alt text](images/cambio2R.png)

3.En el archivo `CliDao` fue agregada la consulta `getByCorporateId` para poder validar cédulas jurídicas duplicadas.
   
   ![alt text](images/cambio3.png)

4.En `CliRepository` fue agregado `isCorporateIdDuplicated` para validar que la cédula jurídica no se repita.
   
   ![alt text](images/cambio4.png)

5.En el archivo `CliViewModel` fue agregado `isCorporateIdDuplicated` como método de validación para usar posteriormente en `CliCrudActivity`.
   
   ![alt text](images/cambio5.png)

6.En `CliCrudActivity` se hicieron varios cambios, entre ellos que ahora se cargan provincias desde Room y se filtran en cascada los cantones y distritos según la selección.
   
   ![alt text](images/Cambio6.png)

7.En `CliCrudActivity` también se agregó que, al editar un cliente existente, se selecciona automáticamente la provincia/cantón/distrito guardados.
   
   ![alt text](images/cambio7.2.png)
   
   ![alt text](images/cambio7.2.png)

8.En `CliCrudActivity` se aplicaron validaciones en `doSave()` para: cédula jurídica de 10 dígitos, provincia/cantón/distrito obligatorios, al menos un servicio seleccionado, y verificación de cédula jurídica duplicada antes de guardar.
   
   ![alt text](images/cambio8.png)

9.Se cambiaron los `EditText` en el layout `activity_cli_crud` a dropdownlist (`Spinner`) para los campos de Provincia, Cantón y Distrito.

   ![alt text](images/cambio9.png)

---

## Errores encontrados / Soluciones

1.El `CliViewModel.itemsFlow` usaba `repository` (`lateinit var`) y nunca se inicializaba. Se solucionó inicializando `repository` usando `RepositoryFactory` para que exista un valor desde el principio.
   
   ![alt text](images/error1.png)
   
   ![alt text](images/error1R.png)

2.`fetchCatalog()` en el archivo `CliRepository` no guardaba lo recibido por la API en Room. Para solucionarlo se agregó la conversión de la respuesta del API a `CliServiceCatalogEntity` y se llama a `catalogDao.upsertServices` para que los datos persistan en Room.
   
   ![alt text](images/error2.png)
   
   ![alt text](images/error2R.png)

3.En el archivo `CliRepository` el campo `createdBy` nunca se asignaba, quedaba vacío. Se cambió para que `CliRepository.save` consulte la sesión antes de enviar a la API y recupere el `userId`.
   
   ![alt text](images/error3.png)

   ![alt text](images/error3R.png)
   
   ![alt text](images/error3R2.png)

---

## Funcionalidad

### 1.Base de Datos Cargada:
   
   ![alt text](images/funcion1.png)

### 2.Crear Cliente:
   
   ![alt text](images/funcion2.1.png   )
   
   ![alt text](images/funcion2.2.png)

### 3.Cliente modificado:
   
   ![alt text](images/funcion3.png)

### 4.DropdownList (ejemplo):
   
   ![alt text](images/funcion-dropdown.png)