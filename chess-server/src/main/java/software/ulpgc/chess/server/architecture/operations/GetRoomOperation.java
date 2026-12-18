package software.ulpgc.chess.server.architecture.operations;

import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.ports.RoomStore;

public class GetRoomOperation implements Operation<String, Room> {
    private final RoomStore store;

    public GetRoomOperation(RoomStore store) {
        this.store = store;
    }

    @Override
    public Room execute(String code) {
        return store.require(code);
    }
}