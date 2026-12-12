Examen II

Modificaciones

1-El repositorio en bidviewmodel no llamaba o jalaba lo que debe

Solucion: se inicializa con RepositoryFactory.getBidRepository(application) en BidViewModel.kt.

![Problema1](img/img1.png)


2-En BidApiService no habían endpoints,se agregan

![Problema2](img/img2.png)

3-RecordID enviaba la cedula si el campo estaba vacio,se corrige asi: recordId = recordId

![Problema3](img/img3.png)

4-datos quemados de la lista de artículos en bidcrudactivity:

Se soluciona haciendolo una lista vacia : private var articleCodes = mutableListOf()

![Problema4](img/img4.png)

5-Eliminar tomaba la cedula en vez del id en bidcrudactivity:
Se soluciona haciendo que regrese el id actual

![Problema5](img/img5.png)

Evidencia:

![Evidencia1](img/img6.png)

![Evidencia2](img/img7.png)

![Evidencia3](img/img8.png)

no se puede ejecutar el do save por un error,no alcanze a terminar por el tiempo :c