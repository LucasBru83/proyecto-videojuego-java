# TP - AYED Tactics

<p align="center">
   <img src="Banner.png" alt="TP-2c2026"><br>
</p>

## Alumno

- Brunacci, Lucas Ezequiel - 113650

## Entregables

1. [Video de demostración del programa](https://www.enlaceaca.com/)

## Configuración del proyecto

El proyecto está configurado usando [Maven](https://maven.apache.org/),
y puede ser compilado, empaquetado y probado fácilmente usando los siguientes comandos:

### Compilar

```
mvn compile
```

### Empaquetar

```
mvn package
```

### Pruebas

```
mvn test
```

Corre las pruebas de **todas** las entregas. Es lo mismo que hace la corrección automática,
así que es esperable que fallen las de las entregas que todavía no encaraste.

### Pruebas de una entrega

Cada suite está etiquetada con la entrega a la que pertenece, así que se pueden correr
por separado:

```
mvn test -Dgroups=entrega1
```

Para correr una entrega junto con las anteriores, que es como se corrige cada una:

```
mvn test -Dgroups=entrega1,entrega2
```

### Pruebas de un solo TDA

Mientras estás implementando algo puntual conviene correr solamente su suite:

```
mvn test -Dtest=ListaTest -DfailIfNoSpecifiedTests=false
```

También se pueden encadenar varias separándolas con comas:

```
mvn test -Dtest=PilaTest,ColaTest -DfailIfNoSpecifiedTests=false
```

Estas son las suites de cada entrega:

| Entrega | Suites |
| :-- | :-- |
| 1 | `VectorEstaticoTest`, `VectorDinamicoTest`, `MatrizTest`, `RarezaTest`, `EstadisticasTest`, `ComponenteTest`, `CampeonTest`, `BancoTest`, `TableroTest`, `CatalogoTest`, `TiendaTest`, `EjercitoTest` |
| 2 | `ListaTest`, `PilaTest`, `ColaTest`, `ColaPrioridadTest`, `DiccionarioOrdenadoTest`, `ConjuntoOrdenadoTest`, `CampeonCombateTest`, `CombinadorTest`, `CombateTest` |
| 3 | `DiccionarioTest`, `ConjuntoTest` |

## Aclaraciones para el corrector


### Archivos
-----
Los archivos de guardado y configuracion están preparados para ser .txt.

### Formato de los archivos
#### Archivo de guardado
Ubicacion: raiz.

`📄 partida_tft.txt` con formato de guardado de objetos para la entrega 1 *(solo componentes)*.

Serializacion V.1 componente/objeto: 
nombreComponente:EstadisticaAfectada:Bonificacion
```text
ORO:9                      -- Oro del jugador
NIVEL:1                    -- nivel del jugador
[BANCO]                    -- separador
0,Blitzcrank,1,NINGUNO     -- idxBanco,nombreCampeon,estrellas,inventario
1,Veigar,2,NINGUNO         -- idxBanco,nombreCampeon,estrellas,inventario
[TABLERO]                  -- separador
4,7,Veigar,1,NINGUNO       -- idxTablero,nombreCampeon,estrellas,inventario
[INVENTARIO]               -- separador
Espadón:DANIO:15           -- nombreObjeto:EstadisticaAfectada:Bonificacion
Cinturón de Gigante:VIDA:150     -- nombreObjeto:EstadisticaAfectada:Bonificacion
Vara Innecesariamente Larga:DANIO:20 ''
[RESERVA_TIENDA]           -- separador
Garen,81                   -- nombreCampeon,ReservaCopias
Nidalee,81                 -- nombreCampeon,ReservaCopias              ..
Ahri,63                    ..
Blitzcrank,62              ..
Veigar,32                  ..
Draven,18                  ..
Yasuo,9                    ..
[OFERTAS_TIENDA]           -- separador
VACIO                      -- slot 1 tienda
Nidalee                    -- slot 2 tienda
VACIO                      -- slot 3 tienda
VACIO                      -- slot 4 tienda
VACIO                      -- slot 5 tienda
```

`📄 partida_tft.txt` con formato de guardado de objetos para la entrega 1 *(solo componentes)*.

Serializacion V.2 componente: 
```code
C:nombreComponente:estadisticaAfectada:bonificacion
```
Serializacion V.2 objeto: 
```code
O:nombreObjeto:componente1:componente2
```

tipoObjeto = 'C' --> Componente. 'O' --> Objeto combinado por dos componentes.
```text
[...]

[BANCO]                    -- separador
0,Blitzcrank,1,C:Espada:DANIO:10|O:Filo de Maná:Espada:DANIO:10:Lágrimas:MANA_POR_ATAQUE:2 -- idxBanco,nombreCampeon,estrellas,objeto1|objeto2|objeto3

[...]

[INVENTARIO]               -- separador
C:Espadón:DANIO:15           -- tipo:nombreObjeto:estadisticaAfectada:bonificacion
O:Filo de Maná:Espada:DANIO:10:Lagrimas:MANA_POR_ATAQUE:2    -- tipo:nombreObjeto:nombre1:estadistica1:bonificacion1:nombre2:estadistica2:bonificacion2
C:Vara Innecesariamente Larga:DANIO:20

[...]
```
Glosario:

- C: es componente.
- O: es objeto combinado.
- Los objetos equipados se separan con |.
- NINGUNO significa sin objetos.

#### Archivo de configuracion

Ubicacion: raiz.

El orden de los componentes no influye.

componente1,componente2,nombreObjetoResultante

Serializacion componente: 
nombreComponente:EstadisticaAfectada:Bonificacion

`📄 combinaciones_tft.txt`
```text
[COMBINACIONES]
Lágrimas:MANA_POR_ATAQUE:2,Espada:DANIO:10,Filo de Maná
Espada:DANIO:10,Arco:CADENCIA:-10,Filo Veloz
Lágrimas:MANA_POR_ATAQUE:2,Lágrimas:MANA_POR_ATAQUE:2,Bufo Azul
```
-----
`📄 catalogo.txt`

Cada campeón tiene un rasgo.
Rasgos válidos: `GUARDIA`, `ASESINO`, `MAGO`.

Ejemplo:
```text
Garen,COMUN,650,60,1,1,80,10,GUARDIA
Ahri,POCO_COMUN,550,45,4,1,100,15,MAGO
```
Formato:

campeon,rareza,vida,danio,rango,cadencia,manaMaximo,manaPorAtaque,rasgo



## Licencia y Propiedad Intelectual

Todo el código producido por los estudiantes debe ser de código abierto bajo la **Licencia MIT**.

**Aviso Legal:** Este proyecto es un trabajo práctico educativo, **no comercial**. Todos los
recursos visuales y los nombres de campeones, rasgos y objetos del juego original son propiedad
intelectual de **Riot Games** y se utilizan en este repositorio únicamente con fines educativos y
de aprendizaje sobre estructuras de datos y algoritmos.
