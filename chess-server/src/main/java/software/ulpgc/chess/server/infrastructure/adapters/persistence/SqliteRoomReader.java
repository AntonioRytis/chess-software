package software.ulpgc.chess.server.infrastructure.adapters.persistence;

import software.ulpgc.chess.server.architecture.model.Room;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

class SqliteRoomReader {
    private final Connection connection;

    SqliteRoomReader(Connection connection) {
        this.connection = connection;
    }

    Optional<Room> find(String code) {
        return query("SELECT * FROM rooms WHERE code = ?", code).stream().findFirst();
    }

    List<Room> all() {
        return query("SELECT * FROM rooms");
    }

    private List<Room> query(String sql, String... parameters) {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < parameters.length; i++) statement.setString(i + 1, parameters[i]);
            try (ResultSet rows = statement.executeQuery()) {
                List<Room> rooms = new ArrayList<>();
                while (rows.next()) rooms.add(rowFrom(rows).toRoom());
                return rooms;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer la base de datos", e);
        }
    }

    private RoomRow rowFrom(ResultSet rows) throws SQLException {
        return new RoomRow(rows.getString("code"), rows.getString("white"), rows.getString("black"),
                rows.getString("winner"), rows.getString("moves"));
    }
}