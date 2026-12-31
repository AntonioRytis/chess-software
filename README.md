# chess-software

Proyecto de Ingeniería del Software 2 (ULPGC).
Autor: Antonio Rytis Collar Lorenzo

## Qué es

Es un sistema para jugar al ajedrez entre dos personas usando salas. Uno de los jugadores crea una sala, el programa le da un código de 4 letras, y se lo pasa al otro jugador para que se una. A partir de ahí cada uno juega desde su propia ventana. También se puede entrar a mirar una partida sin jugar, ya sea en directo o cuando ya ha terminado.

El proyecto tiene dos partes:

- **chess-server**: el servidor (backend). Tiene las reglas del ajedrez, guarda las salas en una base de datos SQLite y atiende las peticiones de los clientes por HTTP.
- **chess-client**: el cliente (frontend). Es una ventana hecha con Swing donde se ve el tablero y se juega haciendo clic en las casillas.

Como las partidas se guardan en SQLite, si el servidor se apaga y se vuelve a encender, las salas siguen ahí y se puede seguir jugando.

## Requisitos y dependencias

- JDK 25 o superior. Yo lo he hecho con OpenJDK 27, pero el proyecto compila con `release 25`.
- No hace falta instalar Maven: el repositorio trae el Maven Wrapper (`mvnw` y `mvnw.cmd`), que se descarga solo la versión que necesita la primera vez.

| Dependencia | Versión | Para qué la uso |
|---|---|---|
| Javalin | 7.2.4 | El servidor HTTP |
| Gson | 2.15.0 | Convertir entre JSON y objetos Java, en el servidor y en el cliente |
| sqlite-jdbc | 3.54.1.0 | Conectarme a la base de datos SQLite |
| slf4j-simple | 2.0.17 | Javalin la necesita para escribir sus mensajes por consola |
| JUnit Jupiter | 5.11.4 | Los tests |

## Cómo ejecutarlo

Todo se hace desde la raíz del repositorio. En Windows se usa `.\mvnw.cmd` y en Linux o Mac `./mvnw`.

**1. Arrancar el servidor** (en una terminal):

```
.\mvnw.cmd -pl chess-server compile exec:java
```

Cuando salga "Listening on http://localhost:7070/", ya está listo. Se para con `Ctrl + C`.

**2. Arrancar el cliente** (en otra terminal):

```
.\mvnw.cmd -pl chess-client compile exec:java
```

Para jugar los dos en el mismo ordenador, se lanza este comando dos veces, cada uno en su terminal, y salen dos ventanas.

**3. Jugar:**

1. En la primera ventana escribimos un nombre, elegimos color (blancas, negras o al azar) y pulsamos **Crear sala**. En la parte de arriba aparece el código de la sala.
2. En la segunda ventana escribimos otro nombre y el código, y pulsamos **Unirse**. El que se une no elige color: se queda con el que esté libre.
3. Para mover, se hace clic en la pieza (se pone amarilla) y luego en la casilla de destino.
4. Para mirar una partida sin jugar, se escribe el código y se pulsa **Ver**.

**Tests:**

```
.\mvnw.cmd test
```

**Configuración.** Algunas cosas se pueden cambiar con variables de entorno, pero todas tienen un valor por defecto, así que no hace falta tocar nada para probarlo:

| Variable | Valor por defecto | Para qué sirve |
|---|---|---|
| `CHESS_PORT` | 7070 | Puerto del servidor |
| `CHESS_DB` | chess.db | Fichero de la base de datos (se crea solo) |
| `CHESS_MAX_ROOMS` | 50 | Máximo de salas en juego a la vez |
| `CHESS_SERVER` | http://localhost:7070 | Dirección del servidor a la que se conecta el cliente |

Por ejemplo, para usar otro puerto en PowerShell: `$env:CHESS_PORT = "8080"` antes de arrancar el servidor, y `$env:CHESS_SERVER = "http://localhost:8080"` antes de arrancar el cliente.

## Arquitectura del sistema

```
 Ventana de Ana   ─┐
                   ├──  HTTP + JSON  ──>  Servidor (Javalin)  ──>  SQLite (chess.db)
 Ventana de Luis  ─┘
```

Las ventanas no se comunican entre ellas, todo pasa por el servidor. Cuando Ana mueve, el servidor valida el movimiento, lo guarda y le devuelve la sala actualizada. La ventana de Luis le pregunta al servidor cada 2 segundos cómo está la sala, y así le aparece el movimiento de Ana. El cliente nunca toca la base de datos.

Quién hace qué:

| | Cliente | Servidor |
|---|---|---|
| Dibujar el tablero y recoger los clics | Sí | |
| Preguntar qué pieza se elige al coronar | Sí | |
| Decidir si un movimiento es válido | | Sí |
| Saber de quién es el turno y quién ha ganado | Lo enseña | Lo decide |
| Guardar las partidas | | Sí |

## Contrato HTTP

Estas son las peticiones que entiende el servidor. Todas responden con la sala en JSON.

| Método | Ruta | Qué hace | Cuerpo |
|---|---|---|---|
| GET | `/rooms` | Lista las salas que esperan rival | — |
| POST | `/rooms` | Crea una sala (responde 201) | `{"player":"Ana","color":"WHITE"}` |
| GET | `/rooms/{code}` | Devuelve una sala (lo usa el botón **Ver**) | — |
| POST | `/rooms/{code}/join` | Se une a una sala, o vuelve a entrar si ya estabas | `{"player":"Luis"}` |
| POST | `/rooms/{code}/moves` | Hace un movimiento | `{"player":"Ana","from":"e2","to":"e4"}` |
| POST | `/rooms/{code}/resign` | Se rinde | `{"player":"Luis"}` |

Algunos detalles:

- En `color` se puede poner `WHITE`, `BLACK` o `RANDOM`. Si no se pone nada, se sortea.
- En los movimientos se puede añadir `"promotion"` con `QUEEN`, `ROOK`, `BISHOP` o `KNIGHT` para coronar. Si no se pone, el peón se convierte en dama.
- El listado admite un filtro, por ejemplo `/rooms?status=FINISHED` para ver las partidas terminadas.

Así se ve una sala en JSON, después de que Ana haya movido e2-e4:

```json
{
  "code": "W2KM",
  "white": "Ana",
  "black": "Luis",
  "status": "IN_PROGRESS",
  "turn": "BLACK",
  "board": {"a1": "WHITE_ROOK", "e4": "WHITE_PAWN", "...": "..."},
  "moves": ["e2-e4-QUEEN"]
}
```

Cuando algo sale mal, el servidor responde con un código de error y un JSON del tipo `{"error":"mensaje"}`:

| Código | Cuándo pasa | Ejemplo de mensaje |
|---|---|---|
| 400 | La petición está mal o el movimiento no es válido | "Esa pieza no puede moverse así" |
| 404 | La sala no existe | "Sala no encontrada: NOEX" |
| 409 | La petición es correcta pero no se puede hacer ahora | "No es tu turno", "La sala está completa" |
| 500 | Ha fallado algo dentro del servidor, por ejemplo la base de datos | "Error interno del servidor" |

En el cliente, estos errores salen en una ventanita. Además, el cliente distingue tres casos: que el servidor rechace la petición (los errores de arriba), que no se pueda conectar con el servidor o tarde más de 5 segundos, y que la respuesta no sea un JSON válido.

## Arquitectura hexagonal del servidor

La idea es que la lógica del ajedrez no dependa de cosas externas como HTTP o la base de datos. Así, si quisiera cambiar SQLite por otra base de datos, solo tendría que escribir otro adaptador y cambiar una línea del `Main`.

```
architecture/
  model/        Las cosas del ajedrez: Board, Piece, Square, Move, Game, Room, Player...
  domain/       Las reglas: MoveValidator, las reglas en rules/ y cómo se mueve cada pieza en movement/
  operations/   Los casos de uso: CreateRoom, JoinRoom, MakeMove, GetRoom, ListRooms y Resign
  ports/        Las interfaces hacia fuera: RoomStore, CodeGenerator, ColorAssigner
infrastructure/
  adapters/persistence/   SqliteRoomStore: guardar y cargar salas en SQLite
  adapters/http/          Los endpoints de Javalin y la traducción de errores a códigos HTTP
  adapters/random/        El código aleatorio de las salas y el sorteo de color
  Main                    Crea los adaptadores y lo conecta todo
```

- El modelo y las reglas no saben que existen HTTP ni SQLite.
- Las operaciones (casos de uso) trabajan con los puertos, que son interfaces. Por eso en los tests uso un `InMemoryRoomStore` que guarda las salas en memoria, sin necesitar una base de datos.
- Los endpoints de HTTP solo leen la petición, llaman a la operación y escriben la respuesta.

## Arquitectura hexagonal ligera del cliente

En el cliente he aplicado una hexagonal más ligera. Las reglas y los casos de uso del ajedrez ya están en el servidor, así que el cliente no los necesita: solo enseña el tablero y manda las peticiones. Por eso se queda en esto:

```
architecture/
  model/   Lo que el cliente sabe de la sala (RoomState, Seat, Move) y el Observer (CurrentRoom, RoomListener)
  ports/   ChessService: todo lo que el cliente le puede pedir al servidor
infrastructure/
  adapters/http/    HttpChessService: implementa ChessService con peticiones HTTP
  adapters/swing/   La ventana (UI) y los controladores
  Main
```

- **UI (adaptador de entrada):** `ChessWindow`, `BoardPanel`, `RoomActions`... Dibujan y recogen los clics, pero no hacen peticiones.
- **Casos de uso de interacción:** `GameController` (crear sala, unirse, ver, rendirse) y `MoveController` (los clics en el tablero y el movimiento).
- **Puerto de servicio:** `ChessService`. Los controladores solo conocen esta interfaz.
- **Adaptador de comunicación:** `HttpChessService`. Es el único que sabe de HTTP y JSON.

Como los controladores dependen de `ChessService` y no de `HttpChessService`, se puede sustituir el adaptador por un doble de prueba (por ejemplo, una clase que devuelva salas inventadas) sin tocar ni los controladores ni la ventana.

## Cómo se conectan los jugadores

Con un **código de sala** de 4 caracteres que da el servidor al crear la sala. El código no usa letras que se confundan al leerlas o dictarlas, como la O y el 0 o la I y el 1. No hace falta registrarse: basta con un nombre.

- Quien crea la sala elige color o lo sortea.
- Quien se une con el código se queda con el color libre.
- Si a un jugador se le cierra la ventana, al unirse otra vez con su nombre recupera su partida.
- Cualquiera con el código puede entrar a **Ver** la partida sin jugar.

## Modelo de datos

En el código:

| Concepto | Clase | Qué guarda |
|---|---|---|
| Usuario | `Player` | El nombre |
| Sala | `Room` | El código, los jugadores con su color y la partida |
| Partida | `Game` | La posición inicial, los movimientos, el turno y el ganador |
| Movimiento | `Move` | Casilla de origen, casilla de destino y pieza de coronación |
| Estado | `GameStatus` | Esperando rival, en juego o terminada |

En la base de datos uso una sola tabla:

```sql
CREATE TABLE IF NOT EXISTS rooms (
    code TEXT PRIMARY KEY,
    white TEXT,
    black TEXT,
    status TEXT,
    winner TEXT,
    moves TEXT,
    updated_at TEXT
)
```

No guardo cómo está el tablero, sino la lista de movimientos, por ejemplo `"e2-e4-QUEEN,e7-e5-QUEEN"`. Cuando se carga una sala, se vuelven a jugar todos los movimientos desde la posición inicial. Lo hice así porque es más sencillo de guardar y porque el tablero que sale siempre cumple las reglas, ya que se ha construido jugando.

Todas las consultas van con `PreparedStatement` y parámetros `?`, para que nadie pueda meter SQL a través de un nombre o un código de sala (inyección SQL).

## Lo que he añadido por mi cuenta

Partí de los ejemplos que vimos en clase y les añadí estas cosas:

- **Elegir color o sortearlo** al crear la sala, como hacen a veces los jugadores profesionales antes de empezar.
- **Elegir la pieza al coronar.** Cuando un peón llega a la última fila, sale una ventana para elegir entre dama, torre, alfil o caballo, igual que en las webs de ajedrez.
- **Cada jugador ve su color abajo.** Si juegas con negras, el tablero sale girado. Además, el título de la ventana dice quién eres y con qué color juegas, para no confundir las ventanas.
- **Modo espectador e histórico.** Con el botón **Ver** se puede seguir una partida en directo o repasar una que ya ha terminado, con todas sus jugadas. Lo añadí porque así el registro de partidas sirve para algo: se pueden consultar después.
- **Volver a la partida.** Si se te cierra la ventana, al unirte otra vez a tu sala con tu nombre recuperas la partida donde la dejaste.
- **Límite de salas activas**, configurable con `CHESS_MAX_ROOMS`, para que no se puedan crear salas sin fin.
- **Recorrer la partida en el código.** `Game` implementa `Iterable<Board>`, así que con un `for` se pueden recorrer todas las posiciones por las que ha pasado la partida (lo hace la clase `GameReplay`).

## Patrones y principios que he usado

| Qué | Dónde está |
|---|---|
| Factory Method | `Square.of("e4")`, `Board.initial()`, `Move.of(...)`, `SqliteRoomStore.createWith(...)` |
| Strategy | Cada pieza tiene su forma de moverse (`PieceMovement`), y cada regla es una `Rule` |
| Command | Cada caso de uso es una `Operation` con su `execute` |
| Adapter | `SqliteRoomStore`, `HttpChessService` y los generadores aleatorios |
| Decorator | `SequentialHandler` envuelve los endpoints para que se atiendan de uno en uno |
| Iterator | `Game` y `GameReplay` |
| Observer | `CurrentRoom` avisa al tablero, a la etiqueta de estado, a la lista de jugadas y al título cuando cambia la sala |
| API fluyente | `game.play(...).play(...)`, porque `play` devuelve la propia partida |
| Composición | `QueenMovement` se mueve como torre o como alfil, reutilizando esas dos clases |
| SOLID | Cada clase hace una sola cosa; se pueden añadir reglas o paneles nuevos sin tocar lo que ya hay; y las operaciones y la ventana dependen de interfaces, no de clases concretas |

## Capturas

Crear una sala (en este caso el sorteo dio negras, por eso el tablero sale girado):

![Sala creada esperando rival](docs/sala.png)

Una partida con las dos ventanas abiertas, cada una con su color abajo y la lista de jugadas a la derecha:

![Partida entre dos ventanas](docs/partida.png)

Histórico de una partida terminada, visto con el botón **Ver**:

![Histórico de una partida](docs/historial.png)

Lo que sale cuando intentas hacer algo que no está permitido:

![Error al mover](docs/error.png)

## Cómo lo he comprobado

**Tests automáticos: 91 en total, todos pasan.**

- Servidor (88): el modelo, las reglas de cada pieza, las operaciones usando el `InMemoryRoomStore` en vez de la base de datos, y SQLite con una carpeta temporal para no tocar la de verdad.
- Cliente (3): la selección de movimientos con los dos clics.

**Desde una copia limpia.** Cloné el repositorio en otra carpeta y desde ahí pasé `.\mvnw.cmd test` (BUILD SUCCESS) y arranqué el servidor y el cliente con los comandos de arriba, sin IntelliJ.

**Pruebas con curl.** Con el servidor encendido, probé cada petición a mano desde la terminal:

```
POST /rooms {"player":"Ana","color":"WHITE"}    ->  201, se crea la sala W2KM
POST /rooms/W2KM/join {"player":"Luis"}         ->  200, la partida empieza
POST /rooms/W2KM/moves  Ana  e2 -> e4           ->  200, ahora le toca a negras
POST /rooms/W2KM/moves  Ana  d2 -> d4           ->  409 {"error":"No es tu turno"}
POST /rooms/W2KM/moves  Luis e7 -> e4           ->  400 {"error":"Esa pieza no puede moverse así"}
GET  /rooms/NOEX                                ->  404 {"error":"Sala no encontrada: NOEX"}
```

**Persistencia.** Paré el servidor, lo volví a arrancar y la sala W2KM seguía con sus jugadores y sus movimientos.

**Con las ventanas:**

| Prueba | Resultado |
|---|---|
| Crear una sala y unirse desde otra ventana | Las dos ven la partida empezar |
| Mover en una ventana | El movimiento aparece en la otra en unos 2 segundos |
| Mover cuando no te toca | Sale "No es tu turno" |
| Unirse con el desplegable en el mismo color que el rival | Te toca el color libre igualmente |
| Unirse a una sala llena | Sale "La sala está completa" |
| Cerrar la ventana de un jugador y unirse otra vez | Recupera su partida con su color |
| Pulsar **Ver** desde una tercera ventana | Se ve la partida en directo y no deja mover |
| Pulsar **Ver** en una partida terminada | Se ve el resultado y todas las jugadas |
| Arrancar el cliente con el servidor apagado | Sale "No hay conexión con http://localhost:7070" |

## Lo que falta o se podría mejorar

- **No hay jaque ni jaque mate.** La partida acaba cuando se captura el rey o cuando alguien se rinde. Tampoco están el enroque, la captura al paso ni las tablas.
- **No hay contraseñas.** El servidor se cree el nombre que le llega en cada petición. Si alguien sabe el código de una sala y el nombre de un jugador, podría mover por él. Para arreglarlo, el servidor tendría que darle a cada jugador un código secreto (un token) al crear la sala o al unirse, y pedírselo en cada movimiento.
- **No se avisa si el rival se desconecta.** El cliente sí avisa cuando no puede conectar con el servidor, pero si el rival cierra su ventana, el otro jugador no se entera. Se podría hacer guardando cuándo pregunta cada jugador por última vez.
- **El servidor atiende las peticiones de una en una.** Lo hice así con `SequentialHandler` para no tener problemas si dos jugadores mueven a la vez. Con dos jugadores por sala no se nota, pero con muchas salas a la vez las peticiones tendrían que esperar su turno.
- **El cliente pregunta cada 2 segundos.** Por eso el movimiento del rival puede tardar un poco en aparecer. Lo ideal sería que el servidor avisara él mismo, por ejemplo con WebSockets.
- **Si el servidor tarda en responder, la ventana se queda congelada** hasta que llega la respuesta (como mucho 5 segundos), porque las peticiones se hacen desde el mismo hilo que dibuja la ventana.
- **Avisos de seguridad en una dependencia.** Javalin trae por dentro una versión de la librería ASM con vulnerabilidades conocidas. El proyecto no usa esa parte directamente, pero lo dejo apuntado.