package software.ulpgc.chess.server.architecture.operations;

import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.ports.RoomStore;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

class InMemoryRoomStore implements RoomStore {
    private final Map<String, Room> rooms = new HashMap<>();

    @Override
    public void save(Room room) { rooms.put(room.code(), room); }

    @Override
    public Optional<Room> find(String code) { return Optional.ofNullable(rooms.get(code)); }

    @Override
    public List<Room> all() { return List.copyOf(rooms.values()); }
}