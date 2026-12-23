package software.ulpgc.chess.server.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.server.architecture.model.GameStatus;
import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;
import software.ulpgc.chess.server.architecture.model.board.Square;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class SqliteRoomStoreTest {

    @TempDir
    Path folder;

    private SqliteRoomStore openStore() {
        return SqliteRoomStore.createWith(folder.resolve("chess.db").toFile());
    }

    private Room gameInProgress() {
        Room room = new Room("SALA1", new Player("Ana"), Color.WHITE);
        room.join(new Player("Luis"));
        return room;
    }

    @Test
    void savesAndLoadsARoomWithItsMoves() {
        Room room = gameInProgress();
        room.game().play(Move.of("e2", "e4")).play(Move.of("e7", "e5"));

        try (SqliteRoomStore store = openStore()) {
            store.save(room);
            Room loaded = store.find("SALA1").orElseThrow();

            assertEquals(Color.BLACK, loaded.colorOf(new Player("Luis")).orElseThrow());
            assertEquals(room.game().moves(), loaded.game().moves());
            assertTrue(loaded.game().board().pieceAt(Square.of("e5")).isPresent());
        }
    }

    @Test
    void roomsSurviveClosingAndReopeningTheDatabase() {
        try (SqliteRoomStore store = openStore()) {
            store.save(new Room("SALA1", new Player("Ana"), Color.BLACK));
        }
        try (SqliteRoomStore store = openStore()) {
            Room loaded = store.find("SALA1").orElseThrow();

            assertEquals(GameStatus.WAITING_FOR_OPPONENT, loaded.status());
            assertEquals(Color.BLACK, loaded.colorOf(new Player("Ana")).orElseThrow());
        }
    }

    @Test
    void keepsTheWinnerOfAResignedGame() {
        Room room = gameInProgress();
        room.game().resign(Color.WHITE);

        try (SqliteRoomStore store = openStore()) {
            store.save(room);
            Room loaded = store.find("SALA1").orElseThrow();

            assertEquals(GameStatus.FINISHED, loaded.status());
            assertEquals(Color.BLACK, loaded.game().winner().orElseThrow());
        }
    }

    @Test
    void savingAgainUpdatesTheSameRoom() {
        Room room = new Room("SALA1", new Player("Ana"), Color.WHITE);

        try (SqliteRoomStore store = openStore()) {
            store.save(room);
            room.join(new Player("Luis"));
            store.save(room);

            assertEquals(1, store.all().size());
            assertEquals(GameStatus.IN_PROGRESS, store.find("SALA1").orElseThrow().status());
        }
    }

    @Test
    void unknownRoomIsNotFound() {
        try (SqliteRoomStore store = openStore()) {
            assertTrue(store.find("NOEXISTE").isEmpty());
        }
    }

    @Test
    void failsWithAClearErrorWhenTheDatabaseCannotBeOpened() {
        assertThrows(IllegalStateException.class,
                () -> SqliteRoomStore.createWith(folder.resolve("no/existe/chess.db").toFile()));
    }
}