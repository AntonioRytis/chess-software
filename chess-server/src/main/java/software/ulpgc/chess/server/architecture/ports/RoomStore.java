package software.ulpgc.chess.server.architecture.ports;

import software.ulpgc.chess.server.architecture.model.Room;

import java.util.List;
import java.util.Optional;

public interface RoomStore {
    void save(Room room);

    Optional<Room> find(String code);

    List<Room> all();
}