package software.ulpgc.chess.server.infrastructure.adapters.persistence;

import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;

record RoomRow(String code, String white, String black, String winner, String moves) {

    Room toRoom() {
        Room room = white != null
                ? new Room(code, new Player(white), Color.WHITE)
                : new Room(code, new Player(black), Color.BLACK);
        if (white != null && black != null) room.join(new Player(black));
        MoveNotation.parse(moves).forEach(room.game()::play);
        if (winner != null && !room.game().isOver()) room.game().resign(Color.valueOf(winner).opposite());
        return room;
    }
}