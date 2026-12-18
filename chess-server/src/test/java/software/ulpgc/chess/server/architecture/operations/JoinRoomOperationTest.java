package software.ulpgc.chess.server.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.GameStatus;
import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class JoinRoomOperationTest {

    private final InMemoryRoomStore store = new InMemoryRoomStore();
    private final JoinRoomOperation join = new JoinRoomOperation(store);

    JoinRoomOperationTest() {
        store.save(new Room("SALA1", new Player("Ana"), Color.WHITE));
    }

    @Test
    void joiningStartsTheGame() {
        Room room = join.execute(new JoinRoomOperation.Request("SALA1", "Luis"));

        assertEquals(GameStatus.IN_PROGRESS, room.status());
        assertEquals(Color.BLACK, room.colorOf(new Player("Luis")).orElseThrow());
    }

    @Test
    void acceptsTheCodeInLowercaseAndWithSpaces() {
        Room room = join.execute(new JoinRoomOperation.Request("  sala1 ", "Luis"));

        assertEquals(GameStatus.IN_PROGRESS, room.status());
    }

    @Test
    void rejectsUnknownRooms() {
        assertThrows(NoSuchElementException.class,
                () -> join.execute(new JoinRoomOperation.Request("NOEXISTE", "Luis")));
    }

    @Test
    void rejectsJoiningAFullRoom() {
        join.execute(new JoinRoomOperation.Request("SALA1", "Luis"));

        assertThrows(IllegalStateException.class,
                () -> join.execute(new JoinRoomOperation.Request("SALA1", "Eva")));
    }

    @Test
    void rejectsMissingCode() {
        assertThrows(IllegalArgumentException.class,
                () -> join.execute(new JoinRoomOperation.Request("", "Luis")));
    }
}