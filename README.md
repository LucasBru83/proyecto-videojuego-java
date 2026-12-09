# TP - AYED Tactics

<p align="center">
   <img src="Banner.png" alt="TP-2c2026"><br>
</p>

## Alumno

- Brunacci, Lucas Ezequiel - 113650

## Qué es y cómo verlo

**AYED Tactics** es una versión reducida de *Teamfight Tactics (TFT)* en Java 21 puro,
donde la tienda, el tablero, el combate y las sinergias se resuelven con estructuras de
datos implementadas a mano (vectores, listas, cola de prioridad, árbol de búsqueda, hash y grafos).

🎥 **Video de demostración:** [https://youtu.be/LdhkyCC14Qc](https://youtu.be/LdhkyCC14Qc)

### Requisitos
- Java 21 o superior
- Maven 3.9 o superior

### Instalación y ejecución

```bash
git clone https://github.com/LucasBru83/proyecto-videojuego-java.git
cd proyecto-videojuego-java
mvn compile
java -cp target/classes org.ayed.Main
```
Ejecutá los comandos desde la raíz del proyecto: el programa lee catalogo.txt,
combinaciones_tft.txt y partida_tft.txt.

En Windows: Abrir Terminal y ejecutá chcp 65001 para que se vean bien los emojis.
Qué podés hacer
- Ver el estado del ejército (oro, nivel, banco y tablero).
- Comprar campeones y refrescar la tienda.
- Desplegar campeones y equipar objetos.
- Combatir y jugar la partida de 10 combates.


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

`📄 partida_tft.txt` con formato de guardado de objetos para la __entrega 1__ *(solo componentes)*.

Serializacion V.1 componente/objeto: 
nombreComponente:EstadisticaAfectada:Bonificacion
```text
COMBATE:1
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

`📄 partida_tft.txt` con formato de guardado de objetos para la __entrega 2__ *(componentes y objetos)*.

Serializacion V.2 componente: 
```code
C:nombreComponente:estadisticaAfectada:bonificacion
```
Serializacion V.2 objeto: 
```code
O:nombreObjeto:componente1:componente2
```

tipoObjeto = '**C**' --> Componente. '**O**' --> Objeto combinado por dos componentes.
```text
[...]

[BANCO]                    -- separador
0,Blitzcrank,1,C:Espada:DANIO:10|O:Filo de Maná:Espada:DANIO:10:Lágrimas:MANA_POR_ATAQUE:2 
-- idxBanco,nombreCampeon,estrellas,objeto1|objeto2|objeto3

[...]

[INVENTARIO]                 -- separador
C:Espadón:DANIO:15           -- tipo:nombreObjeto:estadisticaAfectada:bonificacion
O:Filo de Maná:Espada:DANIO:10:Lagrimas:MANA_POR_ATAQUE:2    -- tipo:nombreObjeto:nombre1:estadistica1:bonificacion1:nombre2:estadistica2:bonificacion2
C:Vara Innecesariamente Larga:DANIO:20

[...]
```
**Glosario:**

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
Vara Innecesariamente Larga:DANIO:20,Cinturón de Gigante:VIDA:150,Vara del Coloso
```
-----
`📄 catalogo.txt`

Cada campeón tiene un rasgo.
Rasgos válidos: `GUARDIA`, `ASESINO`, `MAGO`.

```text
Garen,COMUN,650,40,1,1,80,10,GUARDIA
Nidalee,COMUN,500,50,2,3,60,10,ASESINO
Ahri,POCO_COMUN,550,45,2,1,100,15,MAGO
Blitzcrank,POCO_COMUN,800,55,1,3,120,20,GUARDIA
Veigar,RARA,500,30,2,1,75,10,MAGO
Draven,EPICA,700,85,1,3,50,10,ASESINO
Yasuo,LEGENDARIA,950,90,1,2,40,10,ASESINO
Lux,COMUN,500,50,2,4,80,10,MAGO
Annie,RARA,600,55,1,5,90,15,MAGO
```
**Formato:**

campeon,rareza,vida,danio,rango,cadencia,manaMaximo,manaPorAtaque,rasgo

## Formato del trabajo
*En esta sección se repesarán __justificaciones__, diseños de cada estructura, breves explicaciones de como se llevó a cabo cada entrega, etc...*
### Entrega 1 - La tienda y el ejercito.
TDAS: VectorEstatico, VectorDinamico, Matriz.

Se modeló la economía y la preparación del jugador usando solo los TDAs propios.

- **VectorEstatico**: banco de 9 posiciones y 5 ofertas de tienda. La capacidad es fija, los huecos se representan con `null` y el acceso por índice es O(1).
- **VectorDinamico**: catálogo, reserva de copias, inventario y objetos equipados. Crecen/decrecen durante la partida y se recorren por índice.
- **Matriz**: tablero 8×8, por el acceso O(1) a `(fila, columna)`.
- La compra es atómica: se valida oro, reserva, banco y oferta antes de modificar cualquier estructura.
- La partida se guarda en `partida_tft.txt` en texto plano.


### Entrega 2 - El combate y los objetos.
TDAS: Lista, Pila, Cola, Arbol Busqueda Binaria, Cola de Prioridad.

El combate se resolvió en ciclos discretos.

- **ColaPrioridad (heap)**: cola de turnos ordenada por el próximo ciclo de acción. Al actuar, cada `Combatiente` vuelve a encolarse en `cicloActual + cadencia`; insertar y extraer cuestan O(log n) y ningún campeón queda postergado.
- **Lista**: recorridos y devolución de elementos (por ejemplo, sinergias).
- **Pila**: reconstrucción inversa de caminos.
- **Cola**: BFS y recorridos por niveles.
- **DiccionarioOrdenado (ABB)**: combinaciones de objetos. La clave `ClaveCombinacion` normaliza el par para que `(A,B)` y `(B,A)` sean la misma; la búsqueda es O(log n) promedio.
- Cada acción genera un `EventoCombate`; si la distancia al objetivo es menor o igual al rango se ataca, si no se busca el camino y se avanza.
- La serialización V2 usa `C:` y `O:` y mantiene compatibilidad con el formato V1.


### Entrega 3 - Movimiento y sinergias.
TDAS: Diccionario (Hash), Grafo (Algoritmos de busqueda).

El movimiento se resolvió con un grafo y las sinergias con hash y conjuntos.

- **Grafo**: cada `Casilla` es un vértice y se conectan las vecinas ortogonales con peso 1.
- **BuscadorCamino**: BFS con `Cola`, `Matriz<Boolean>` de visitados y `Matriz<Casilla>` de anteriores; reconstruye el camino con una `Pila`.
- **Diccionario (hash)**: asocia `Rasgo -> Conjunto<String>` de nombres aportantes, evitando repetidos y permitiendo consultar por rasgo en O(1) promedio.
- **ConjuntoOrdenado + ComparadorSinergia**: guarda y ordena las sinergias activas por cantidad de aportantes y, en empate, por `Rasgo.ordinal()`.
- Cada rasgo tiene un umbral; al activarse, su bonificación se aplica a todo el bando una sola vez por combate.
- **Partida + FabricaEnemigos**: encadenan 10 combates con enemigos deterministas según el número de combate. Ganar da oro y sube nivel, empatar avanza y perder termina.
- El número de combate se persiste en `partida_tft.txt`.


## Clases nuevas implementadas
> Solo se listan las clases/archivos que agregué. Los TDAs que ya venían como esqueleto se indican aparte.

### Entrega 1 - La tienda y el ejército.
#### org.ayed.tft.tienda (Paquete existente)
- **ReservaCopias**: asocia un campeón del catálogo con sus copias disponibles y controla sumar/restar copias. La usa la tienda como reserva compartida y finita.

### Entrega 2 - El combate y los objetos.
#### org.ayed.tft.objeto (Paquete existente)
- **ComponentesObjeto (interface)**: define cómo obtener los dos componentes que forman un objeto combinado.
- **SerializadorObjetos**: convierte componentes y objetos combinados a/desde el formato de texto (V1 y V2), usando el `Combinador` de la partida.
- **Combinador** (clase existente; clases internas nuevas):
  - **ClaveCombinacion** (`private static class`): normaliza el par de componentes para que `A-B` y `B-A` sean la misma clave.
  - **ComparadorClaveCombinacion** (`private static class`): compara claves normalizadas para el `DiccionarioOrdenado`.
  - **ObjetoCombinado** (`private static class`): guarda el objeto resultante (nombre + dos componentes) y suma sus bonificaciones.

#### org.ayed.tft.combate (Paquete existente)
- **Combatiente**: referencia a un campeón dentro del combate; guarda bando, posición, objetivo y próximo ciclo de acción.
- **EventoCombate**: registra una acción de un ciclo (ataque con daño/muerte/habilidad o movimiento con casillas de origen/destino).

#### org.ayed (capa de entrada, agregada en la entrega 2)
- **ConfiguracionInicial**: carga el catálogo y las combinaciones desde los `.txt`.
- **FabricaEnemigos**: arma el tablero enemigo de forma determinista según el número de combate (1 a 10).
- **ConsolaCombate**: ejecuta el combate ciclo a ciclo y dibuja tablero, eventos y resultado por consola.
- **Partida**: sesión jugador vs. enemigos; encadena los 10 combates y aplica oro, nivel y fin de partida.

### Entrega 3 - Movimiento y sinergias.
#### `org.ayed.tft.sinergia` (PAQUETE NUEVO)
- **Rasgo (Enum)**: rasgo del campeón (`GUARDIA`, `ASESINO`, `MAGO`) con su umbral, estadística afectada y bonificación.
- **CalculadorSinergias**: agrupa los campeones por rasgo con `Diccionario<Rasgo, Conjunto<String>>`, detecta las sinergias activas y las aplica al bando.
- **ComparadorSinergia**: ordena las sinergias por cantidad de aportantes y, si empatan, por `Rasgo.ordinal()`.
- **SinergiaActiva**: representa una sinergia activada (rasgo + cantidad de aportantes); es la clave del `ConjuntoOrdenado`.

#### org.ayed.tft.tablero (Paquete existente)
- **Casilla**: vértice del grafo que representa una posición (fila, columna); implementa `equals`/`hashCode` y distancia Manhattan.
- **BuscadorCamino**: construye el grafo del tablero (vértices y aristas ortogonales de peso 1) y calcula el camino más corto con BFS.

#### TDAs completados (no son archivos nuevos)
- **Diccionario** (hash abierto), **Conjunto** y **ConjuntoOrdenado**: usados para las sinergias.
- **Grafo** (de la cátedra): usado por `BuscadorCamino`.



## Licencia y Propiedad Intelectual

Todo el código producido por los estudiantes debe ser de código abierto bajo la **Licencia MIT**.

**Aviso Legal:** Este proyecto es un trabajo práctico educativo, **no comercial**. Todos los
recursos visuales y los nombres de campeones, rasgos y objetos del juego original son propiedad
intelectual de **Riot Games** y se utilizan en este repositorio únicamente con fines educativos y
de aprendizaje sobre estructuras de datos y algoritmos.
