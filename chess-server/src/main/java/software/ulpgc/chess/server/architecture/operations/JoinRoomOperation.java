package software.ulpgc.chess.server.architecture.operations;

import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.ports.RoomStore;

import java.util.NoSuchElementException;

public class JoinRoomOperation implements Operation<JoinRoomOperation.Request, Room> {

    public record Request(String code, String playerName) {
        public Request {
            if (code == null || code.isBlank()) throw new IllegalArgumentException("Falta el código de la sala");
            code = code.trim().toUpperCase();
        }
    }

    private final RoomStore store;

    public JoinRoomOperation(RoomStore store) {
        this.store = store;
    }

    @Override
    public Room execute(Request request) {
        Room room = store.find(request.code())
                .orElseThrow(() -> new NoSuchElementException("Sala no encontrada: " + request.code()));
        room.join(new Player(request.playerName()));
        store.save(room);
        return room;
    }
}