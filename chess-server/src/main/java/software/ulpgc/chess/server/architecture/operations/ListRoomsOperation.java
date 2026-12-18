package software.ulpgc.chess.server.architecture.operations;

import software.ulpgc.chess.server.architecture.model.GameStatus;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.ports.RoomStore;

import java.util.List;

public class ListRoomsOperation implements Operation<GameStatus, List<Room>> {
    private final RoomStore store;

    public ListRoomsOperation(RoomStore store) {
        this.store = store;
    }

    @Override
    public List<Room> execute(GameStatus status) {
        return store.all().stream().filter(room -> room.status() == status).toList();
    }
}