package software.ulpgc.chess.server.architecture.operations;

import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.ports.RoomStore;

public class JoinRoomOperation implements Operation<JoinRoomOperation.Request, Room> {

    public record Request(String code, String playerName) {}

    private final RoomStore store;

    public JoinRoomOperation(RoomStore store) {
        this.store = store;
    }

    @Override
    public Room execute(Request request) {
        Room room = store.require(request.code());
        room.join(new Player(request.playerName()));
        store.save(room);
        return room;
    }
}