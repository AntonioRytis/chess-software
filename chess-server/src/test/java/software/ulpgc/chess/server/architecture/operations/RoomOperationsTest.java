package software.ulpgc.chess.server.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.GameStatus;
import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class RoomOperationsTest {

    private final InMemoryRoomStore store = new InMemoryRoomStore();

    RoomOperationsTest() {
        Room room = new Room("SALA1", new Player("Ana"), Color.WHITE);
        room.join(new Player("Luis"));
        store.save(room);
        store.save(new Room("SALA2", new Player("Eva"), Color.WHITE));
    }

    @Test
    void getsARoomByItsCode() {
        assertEquals("SALA1", new GetRoomOperation(store).execute("sala1").code());
    }

    @Test
    void gettingAnUnknownRoomFails() {
        assertThrows(NoSuchElementException.class, () -> new GetRoomOperation(store).execute("NOEXISTE"));
    }

    @Test
    void listsOnlyTheRoomsWithTheRequestedStatus() {
        List<Room> waiting = new ListRoomsOperation(store).execute(GameStatus.WAITING_FOR_OPPONENT);

        assertEquals(1, waiting.size());
        assertEquals("SALA2", waiting.getFirst().code());
    }

    @Test
    void resigningGivesTheWinToTheOpponent() {
        Room room = new ResignOperation(store).execute(new ResignOperation.Request("SALA1", "Ana"));

        assertEquals(GameStatus.FINISHED, room.status());
        assertEquals(Color.BLACK, room.game().winner().orElseThrow());
    }

    @Test
    void cannotResignWhileWaitingForOpponent() {
        assertThrows(IllegalStateException.class,
                () -> new ResignOperation(store).execute(new ResignOperation.Request("SALA2", "Eva")));
    }
}