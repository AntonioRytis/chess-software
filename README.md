# chess-software

Proyecto de Ingeniería del Software 2 (ULPGC).
Autor: Antonio Rytis Collar Lorenzo

## Qué es

Es un sistema para jugar al ajedrez entre dos personas usando salas. Uno de los jugadores crea una sala, el programa le da un código de 4 letras, y se lo pasa al otro jugador para que se una. A partir de ahí cada uno juega desde su propia ventana.

El proyecto tiene dos partes:

- **chess-server**: el servidor. Tiene las reglas del ajedrez, guarda las salas en una base de datos SQLite y atiende las peticiones de los clientes por HTTP.
- **chess-client**: el cliente. Es una ventana hecha con Swing donde se ve el tablero y se juega haciendo clic en las casillas.

Como las partidas se guardan en SQLite, si el servidor se apaga y se vuelve a encender, las salas siguen ahí y se puede seguir jugando.

## Arquitectura hexagonal

La idea principal del proyecto es que la lógica del ajedrez no dependa de cosas externas como HTTP, la base de datos o la ventana. Así, si mañana quisiera cambiar SQLite por otra base de datos, o Swing por una web, solo tendría que cambiar el adaptador correspondiente.

En el **servidor** he aplicado la hexagonal completa:

```
architecture/
  model/        Las cosas del ajedrez: Board, Piece, Square, Move, Game, Room, Player...
  domain/       Las reglas: MoveValidator, las reglas en rules/ y cómo se mueve cada pieza en movement/
  operations/   Los casos de uso: crear sala, unirse, mover, consultar, listar y rendirse
  ports/        Las interfaces hacia fuera: RoomStore, CodeGenerator, ColorAssigner
infrastructure/
  adapters/persistence/   Guardar y cargar salas en SQLite
  adapters/http/          Los endpoints de Javalin y la traducción de errores a códigos HTTP
  adapters/random/        El código aleatorio de las salas y el sorteo de color
  Main                    Crea los adaptadores y lo conecta todo
```

El modelo y las reglas no saben que existe HTTP ni SQLite. Las operaciones trabajan con los puertos (interfaces), y gracias a eso en los tests uso un `InMemoryRoomStore` que guarda las salas en memoria, sin necesitar una base de datos.

En el **cliente** he aplicado una hexagonal más ligera. Las reglas y los casos de uso ya están en el servidor, así que el cliente no los necesita: solo enseña el tablero y manda las peticiones. Por eso se queda en esto:

```
architecture/
  model/   Lo que el cliente sabe de la sala (RoomState, Seat, Move) y el Observer (CurrentRoom, RoomListener)
  ports/   ChessService, que es todo lo que el cliente le puede pedir al servidor
infrastructure/
  adapters/http/    HttpChessService, que implementa ChessService haciendo peticiones HTTP
  adapters/swing/   La ventana: tablero, botones, lista de jugadas...
  Main
```

La ventana solo conoce la interfaz `ChessService`, no sabe que por debajo hay HTTP. Si quisiera probar la ventana sin servidor, bastaría con hacer otra implementación de `ChessService` que devolviera salas inventadas.

## Cómo funciona el sistema

```
 Ventana de Ana   ─┐
                   ├──  HTTP + JSON  ──>  Servidor (Javalin)  ──>  SQLite (chess.db)
 Ventana de Luis  ─┘
```

Las dos ventanas no se comunican entre ellas, todo pasa por el servidor. Cuando Ana mueve, el servidor valida el movimiento, lo guarda y le devuelve la sala actualizada. La ventana de Luis le pregunta al servidor cada 2 segundos cómo está la sala, y así le aparece el movimiento de Ana.

## Requisitos

- JDK 25 o superior. Yo lo he hecho con OpenJDK 27, pero el proyecto compila con `release 25`.
- Maven. Es un proyecto multimódulo: el `pom.xml` de la raíz agrupa los dos módulos.

Dependencias:

| Dependencia | Versión | Para qué la uso |
|---|---|---|
| Javalin | 7.2.4 | El servidor HTTP |
| Gson | 2.15.0 | Convertir entre JSON y objetos Java, en el servidor y en el cliente |
| sqlite-jdbc | 3.54.1.0 | Conectarme a la base de datos SQLite |
| slf4j-simple | 2.0.17 | Javalin la necesita para escribir sus mensajes por consola |
| JUnit Jupiter | 5.11.4 | Los tests |

## Cómo ejecutarlo

1. Arrancamos el servidor con el `Main` de `chess-server` (en `infrastructure`). Cuando salga "Listening on http://localhost:7070/", ya está listo.
2. Arrancamos el cliente con el `Main` de `chess-client` (en `infrastructure`). Para jugar los dos en el mismo ordenador hay que abrirlo dos veces. En IntelliJ, por defecto no deja, así que hay que ir a Edit Configurations > Modify options y marcar "Allow multiple instances".
3. En la primera ventana escribimos un nombre, elegimos color (blancas, negras o al azar) y pulsamos **Crear sala**. En la parte de arriba aparece el código de la sala.
4. En la segunda ventana escribimos otro nombre y el código, y pulsamos **Unirse**. El que se une no elige color: se queda con el que esté libre.
5. Para mover, se hace clic en la pieza (se pone amarilla) y luego en la casilla de destino.

Algunas cosas se pueden cambiar con variables de entorno, pero todas tienen un valor por defecto, así que no hace falta tocar nada para probarlo:

| Variable | Valor por defecto | Para qué sirve |
|---|---|---|
| `CHESS_PORT` | 7070 | Puerto del servidor |
| `CHESS_DB` | chess.db | Fichero de la base de datos |
| `CHESS_MAX_ROOMS` | 50 | Máximo de salas en juego a la vez |
| `CHESS_SERVER` | http://localhost:7070 | Dirección del servidor a la que se conecta el cliente |

Para pasar los tests: `mvn test` desde la raíz del proyecto.

## Contrato HTTP

Estas son las peticiones que entiende el servidor. Todas responden con la sala en JSON.

| Método | Ruta | Qué hace | Cuerpo |
|---|---|---|---|
| GET | `/rooms` | Lista las salas que esperan rival | — |
| POST | `/rooms` | Crea una sala (responde 201) | `{"player":"Ana","color":"WHITE"}` |
| GET | `/rooms/{code}` | Devuelve una sala | — |
| POST | `/rooms/{code}/join` | Se une a una sala, o vuelve a entrar si ya estabas | `{"player":"Luis"}` |
| POST | `/rooms/{code}/moves` | Hace un movimiento | `{"player":"Ana","from":"e2","to":"e4"}` |
| POST | `/rooms/{code}/resign` | Se rinde | `{"player":"Luis"}` |

Algunos detalles:

- En `color` se puede poner `WHITE`, `BLACK` o `RANDOM`. Si no se pone nada, se sortea.
- En los movimientos se puede añadir `"promotion"` con `QUEEN`, `ROOK`, `BISHOP` o `KNIGHT` para coronar. Si no se pone, el peón se convierte en dama.
- El listado admite un filtro, por ejemplo `/rooms?status=IN_PROGRESS`.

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

En el cliente, estos errores salen en una ventanita. Además, el cliente distingue tres casos: que el servidor rechace la petición (los errores de arriba), que no se pueda conectar o tarde más de 5 segundos, y que la respuesta no sea un JSON válido.

## Base de datos

Uso una sola tabla:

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

- **Códigos de sala** de 4 caracteres en los que no hay letras que se confundan entre sí, como la O y el 0 o la I y el 1.
- **Elegir color o sortearlo** al crear la sala, como hacen a veces los jugadores profesionales antes de empezar.
- **Elegir la pieza al coronar.** Cuando un peón llega a la última fila, sale una ventana para elegir entre dama, torre, alfil o caballo, igual que en las webs de ajedrez.
- **Cada jugador ve su color abajo.** Si juegas con negras, el tablero sale girado. Además, el título de la ventana dice quién eres y con qué color juegas, para no confundir las dos ventanas.
- **Volver a la partida.** Si se te cierra la ventana, al unirte otra vez a tu sala con tu nombre recuperas la partida donde la dejaste.
- **Límite de salas activas**, configurable con `CHESS_MAX_ROOMS`, para que no se puedan crear salas sin fin.
- **Recorrer la partida.** `Game` implementa `Iterable<Board>`, así que con un `for` se pueden recorrer todas las posiciones por las que ha pasado la partida (lo hace la clase `GameReplay`).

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

Una partida con las dos ventanas abiertas:

![Partida](docs/partida.png)

Lo que sale cuando intentas hacer algo que no está permitido:

![Error](docs/error.png)

## Cómo lo he comprobado

**Tests automáticos.** Hay tests del modelo, de las reglas de cada pieza, de las operaciones (usando el `InMemoryRoomStore`), de la base de datos (con una carpeta temporal para no tocar la de verdad) y de la selección de movimientos del cliente. Todos pasan.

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

**Cliente.** Con el servidor apagado, el cliente avisa con "No hay conexión con http://localhost:7070". Con el servidor encendido, jugué partidas con dos ventanas: los movimientos aparecen en la otra ventana, los errores salen bien, y al cerrar una ventana y volver a unirme recupero la partida.

## Lo que falta o se podría mejorar

- **No hay jaque ni jaque mate.** La partida acaba cuando se captura el rey o cuando alguien se rinde. Tampoco están el enroque, la captura al paso ni las tablas.
- **No hay contraseñas.** El servidor se cree el nombre que le llega en cada petición. Si alguien sabe el código de una sala y el nombre de un jugador, podría mover por él. Para arreglarlo, el servidor tendría que darle a cada jugador un código secreto (un token) al crear la sala o al unirse, y pedírselo en cada movimiento.
- **El servidor atiende las peticiones de una en una.** Lo hice así con `SequentialHandler` para no tener problemas si dos jugadores mueven a la vez. Con dos jugadores por sala no se nota, pero con muchas salas a la vez las peticiones tendrían que esperar su turno.
- **El cliente pregunta cada 2 segundos.** Por eso el movimiento del rival puede tardar un poco en aparecer. Lo ideal sería que el servidor avisara él mismo, por ejemplo con WebSockets.
- **Si el servidor tarda en responder, la ventana se queda congelada** hasta que llega la respuesta (como mucho 5 segundos), porque las peticiones se hacen desde el mismo hilo que dibuja la ventana.
- **Avisos de seguridad en una dependencia.** Javalin trae por dentro una versión de la librería ASM con vulnerabilidades conocidas. El proyecto no usa esa parte directamente, pero lo dejo apuntado.