package software.ulpgc.chess.server.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.board.Color;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    private final Player ana = new Player("Ana");
    private final Player luis = new Player("Luis");

    @Test
    void newRoomWaitsForOpponent() {
        Room room = new Room("K7F2", ana, Color.WHITE);

        assertEquals(GameStatus.WAITING_FOR_OPPONENT, room.status());
    }

    @Test
    void joiningStartsTheGameWithTheFreeColor() {
        Room room = new Room("K7F2", ana, Color.WHITE);
        room.join(luis);

        assertEquals(GameStatus.IN_PROGRESS, room.status());
        assertEquals(Color.BLACK, room.colorOf(luis).orElseThrow());
    }

    @Test
    void creatorCanPlayWithBlack() {
        Room room = new Room("K7F2", ana, Color.BLACK);
        room.join(luis);

        assertEquals(Color.WHITE, room.colorOf(luis).orElseThrow());
    }

    @Test
    void cannotJoinAFullRoom() {
        Room room = new Room("K7F2", ana, Color.WHITE);
        room.join(luis);

        assertThrows(IllegalStateException.class, () -> room.join(new Player("Eva")));
    }

    @Test
    void playerInTheRoomCanJoinAgainToComeBack() {
        Room room = new Room("K7F2", ana, Color.WHITE);
        room.join(luis);
        room.join(ana);

        assertEquals(Color.WHITE, room.colorOf(ana).orElseThrow());
        assertEquals(GameStatus.IN_PROGRESS, room.status());
    }
}