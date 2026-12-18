package software.ulpgc.chess.server.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.GameStatus;
import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;
import software.ulpgc.chess.server.architecture.ports.CodeGenerator;

import static org.junit.jupiter.api.Assertions.*;

class CreateRoomOperationTest {

    private final InMemoryRoomStore store = new InMemoryRoomStore();
    private int counter = 0;
    private final CodeGenerator codes = () -> "SALA" + (++counter);
    private final CreateRoomOperation create = new CreateRoomOperation(store, codes, () -> Color.BLACK, 2);

    @Test
    void createsAndSavesARoomWaitingForOpponent() {
        Room room = create.execute(new CreateRoomOperation.Request("Ana", ColorChoice.WHITE));

        assertEquals("SALA1", room.code());
        assertEquals(GameStatus.WAITING_FOR_OPPONENT, room.status());
        assertTrue(store.find("SALA1").isPresent());
    }

    @Test
    void creatorGetsTheChosenColor() {
        Room room = create.execute(new CreateRoomOperation.Request("Ana", ColorChoice.WHITE));

        assertEquals(Color.WHITE, room.colorOf(new Player("Ana")).orElseThrow());
    }

    @Test
    void randomChoiceUsesTheColorAssigner() {
        Room room = create.execute(new CreateRoomOperation.Request("Ana", ColorChoice.RANDOM));

        assertEquals(Color.BLACK, room.colorOf(new Player("Ana")).orElseThrow());
    }

    @Test
    void rejectsTooManyActiveRooms() {
        create.execute(new CreateRoomOperation.Request("Ana", ColorChoice.WHITE));
        create.execute(new CreateRoomOperation.Request("Luis", ColorChoice.WHITE));

        assertThrows(IllegalStateException.class,
                () -> create.execute(new CreateRoomOperation.Request("Eva", ColorChoice.WHITE)));
    }

    @Test
    void rejectsEmptyPlayerName() {
        assertThrows(IllegalArgumentException.class,
                () -> create.execute(new CreateRoomOperation.Request("", ColorChoice.WHITE)));
    }
}