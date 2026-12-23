package software.ulpgc.chess.server.infrastructure.adapters.http;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;

import static org.junit.jupiter.api.Assertions.*;

class RoomViewTest {

    private String jsonOf(Room room) {
        return new Gson().toJson(new RoomView(room));
    }

    @Test
    void showsTheRoomDataAsText() {
        Room room = new Room("SALA1", new Player("Ana"), Color.WHITE);

        String json = jsonOf(room);

        assertTrue(json.contains("\"code\":\"SALA1\""));
        assertTrue(json.contains("\"white\":\"Ana\""));
        assertTrue(json.contains("\"status\":\"WAITING_FOR_OPPONENT\""));
        assertFalse(json.contains("black"));
    }

    @Test
    void showsTheBoardAndTheMoves() {
        Room room = new Room("SALA1", new Player("Ana"), Color.WHITE);
        room.join(new Player("Luis"));
        room.game().play(Move.of("e2", "e4"));

        String json = jsonOf(room);

        assertTrue(json.contains("\"e4\":\"WHITE_PAWN\""));
        assertTrue(json.contains("\"moves\":[\"e2-e4-QUEEN\"]"));
        assertTrue(json.contains("\"turn\":\"BLACK\""));
    }
}