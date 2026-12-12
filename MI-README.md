1 - El repositorio de mi ShipViewModel no llevava a ningun lado por lo que se rompia al intentarlo
![Problema1](Imagenes/Problema1)

2 - El mi ShipApiService no habia ningun tipo de servicio aplicado solamente estaba el body entonces se le agrego posteriormente
![Problema2](Imagenes/Problema2.png)

3 - Mas que problema como una error a futuro porque los valores que permite son unicamente Int entonces si hay un peso, temperatura o etc puede generar algun problema
![Problema3](Imagenes/Problema3.png)

4 - Mi ShipCatalogDao estaba vacio
![Problema4](Imagenes/Problema4.png)



Muestra de que mi proyecto corre y que se agrega el usuario a la DB
![ProyectoSirviendo](Imagenes/ProyectoSirviendo.png)
![UsuarioDB](Imagenes/UsuarioDB.png)

Lamentablemete no pude lograr hacer que las funciones de CRUD hicieran lo suyo mas alla de resivir de la DB los ya creados y no lo pude resolver por tiempo