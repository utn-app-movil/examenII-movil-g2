1. RentViewModel.kt

Error: La variable repository está como lateinit var pero nunca se inicializa en un bloque init, entonces al abrir la pantalla sale un UninitializedPropertyAccessException.

Solución: Agregar init { repository = RepositoryFactory.getRentRepository(application) } dentro de la clase para que el repositorio se cree junto con el ViewModel.

![](capturas/captura1.png)


2. RentApiService.kt

Error: A los métodos del servicio les faltan las anotaciones de Retrofit (@GET, @POST, @PUT, @DELETE, @Path, @Body), por eso falla la comunicación con la API REST.

Solución: Ponerle a cada método de la interfaz su anotación, por ejemplo @GET("api/rentals"), @POST("api/rentals"), @PUT("api/rentals/{id}") y @DELETE("api/rentals/{id}").

![](capturas/captura2.png)


3. activity_rent_crud.xml

Error: El layout tiene cosas de vehículos y no los campos de alquileres que pide el README.

Solución: Cambiar las vistas de vehículo por los Spinners de ubicación (spnProvince, spnCanton, spnDistrict), el Spinner del inmueble (spnPropertyCode) y los EditText del alquiler (txtMonthlyRent, txtDeposit, txtStartDate, txtEndDate).

![](capturas/captura3.png)


4. RentCrudActivity.kt

Error: Enlaza IDs que no son, carga catálogos equivocados y pone los datos de ubicación fijos en vez de dinámicos.

Solución: Actualizar los findViewById con los controles del XML nuevo, usar TerritoryViewModel para los Spinners en cascada y ajustar las funciones de cargar y guardar.

![](capturas/captura4.png)


5. RentEntity.kt y RentModel.kt

Error: Usan propertyAddress en lugar de propertyCode y les falta el campo endDate que pide la especificación.

Solución: Cambiar propertyAddress por propertyCode, agregar endDate: String en las dos clases y actualizar toDomain() y toEntity().

![](capturas/captura5.png)


6. RentCatalogDao.kt

Error: La interfaz está vacía, no tiene ninguna consulta a la base de datos de Room.

Solución: Agregar la consulta @Query("SELECT * FROM tbl_propiedades") para traer las propiedades y un @Upsert para guardarlas en la base local.

![](capturas/captura6.png)


7. RentRepository.kt

Error: En fetchCatalog se toma el nombre de la propiedad (it.name) y no el código del inmueble (it.code).

Solución: Cambiar it.name por it.code en la lista que devuelve fetchCatalog().

![](capturas/captura7.png)


8. RentListActivity.kt

Error: El filtro de búsqueda sigue usando propertyAddress, que ya no corresponde.

Solución: Cambiar la condición de filterList() para que filtre con it.propertyCode.

![](capturas/captura8.png)


9. Textos fijos en XML y Activity

Error: Hay etiquetas, hints, títulos y mensajes de Toast escritos directo en activity_rent_crud.xml y en RentCrudActivity.kt.

Solución: Pasar todos los textos a res/values/strings.xml y llamarlos con @string/... en el XML o getString(R.string...) en Kotlin.

![](capturas/captura9.png)
