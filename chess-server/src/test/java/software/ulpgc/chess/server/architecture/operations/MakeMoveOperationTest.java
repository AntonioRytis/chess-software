package software.ulpgc.chess.server.architecture.operations;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.domain.MoveValidator;
import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;
import software.ulpgc.chess.server.architecture.model.board.Square;

import static org.junit.jupiter.api.Assertions.*;

class MakeMoveOperationTest {

    private final InMemoryRoomStore store = new InMemoryRoomStore();
    private final MakeMoveOperation makeMove = new MakeMoveOperation(store, MoveValidator.standard());

    MakeMoveOperationTest() {
        Room room = new Room("SALA1", new Player("Ana"), Color.WHITE);
        room.join(new Player("Luis"));
        store.save(room);
        store.save(new Room("SALA2", new Player("Eva"), Color.WHITE));
    }

    @Test
    void validMoveIsPlayed() {
        Room room = makeMove.execute(new MakeMoveOperation.Request("SALA1", "Ana", Move.of("e2", "e4")));

        assertTrue(room.game().board().pieceAt(Square.of("e4")).isPresent());
        assertEquals(Color.BLACK, room.game().turn());
    }

    @Test
    void rejectsMovingOutOfTurn() {
        assertThrows(IllegalStateException.class,
                () -> makeMove.execute(new MakeMoveOperation.Request("SALA1", "Luis", Move.of("e7", "e5"))));
    }

    @Test
    void rejectsPlayersNotInTheRoom() {
        assertThrows(IllegalStateException.class,
                () -> makeMove.execute(new MakeMoveOperation.Request("SALA1", "Eva", Move.of("e2", "e4"))));
    }

    @Test
    void rejectsInvalidMovesWithTheRuleMessage() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> makeMove.execute(new MakeMoveOperation.Request("SALA1", "Ana", Move.of("e2", "e5"))));

        assertEquals("Esa pieza no puede moverse así", error.getMessage());
    }

    @Test
    void rejectsMovingWhileWaitingForOpponent() {
        assertThrows(IllegalStateException.class,
                () -> makeMove.execute(new MakeMoveOperation.Request("SALA2", "Eva", Move.of("e2", "e4"))));
    }
}