package software.ulpgc.chess.server.infrastructure.adapters.persistence;

import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.ports.RoomStore;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class SqliteRoomStore implements RoomStore {
    private final Connection connection;
    private final SqliteRoomWriter writer;
    private final SqliteRoomReader reader;

    private SqliteRoomStore(Connection connection) {
        this.connection = connection;
        this.writer = new SqliteRoomWriter(connection);
        this.reader = new SqliteRoomReader(connection);
    }

    public static SqliteRoomStore createWith(File file) {
        try {
            Connection connection = DriverManager.getConnection("jdbc:sqlite:" + file.getPath());
            SqliteSchema.create(connection);
            return new SqliteRoomStore(connection);
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo abrir la base de datos " + file.getPath(), e);
        }
    }

    @Override
    public void save(Room room) { writer.write(room); }

    @Override
    public Optional<Room> find(String code) { return reader.find(code); }

    @Override
    public List<Room> all() { return reader.all(); }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo cerrar la base de datos", e);
        }
    }
}