package software.ulpgc.chess.server.architecture.ports;

import software.ulpgc.chess.server.architecture.model.Room;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

public interface RoomStore extends AutoCloseable {
    void save(Room room);

    Optional<Room> find(String code);

    List<Room> all();

    default Room require(String code) {
        if (code == null || code.isBlank()) throw new IllegalArgumentException("Falta el código de la sala");
        String normalized = code.trim().toUpperCase();
        return find(normalized).orElseThrow(() -> new NoSuchElementException("Sala no encontrada: " + normalized));
    }

    @Override
    default void close() {}
}