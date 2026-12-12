# Examen 02 de Stacy Camila Montero Monge

## Problemas encontrados

### Problema 01: Repositorio sin inicializar

**Cómo lo encontré:** Revisando la inicialización del viewmodel

![Evidencia del problema 01](evidencias/problema-01.png)

### Problema 02: Los métodos no tienen las anotaciones HTTP de Retrofit

**Cómo lo encontré:** Comparé los métodos del servicio con los endpoints establecidos en el README.

**Cómo lo solucioné:** Agregué las anotaciones HTTP, @Body y @Path correspondientes.

![Evidencia del problema 02](evidencias/problema-02.png)

### Problema 03: el DAO de catálogos estaba vacío.

**Cómo lo solucioné:** agregué los métodos @Upsert y @Query para guardar y consultar la información.

![Evidencia del problema 03](evidencias/problema-03.png)

### Problema 04: los nombres de algunos atributos no coincidían con los solicitados por la API.

**Cómo lo encontré:** comparé los atributos de RecruEntity con la estructura JSON del README.

![Evidencia del problema 04](evidencias/problema-04.png)

