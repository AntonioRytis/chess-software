package software.ulpgc.chess.server.infrastructure.adapters.persistence;

import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Instant;

class SqliteRoomWriter {
    private static final String UPSERT = """
            INSERT INTO rooms (code, white, black, status, winner, moves, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            ON CONFLICT(code) DO UPDATE SET
                white = excluded.white, black = excluded.black, status = excluded.status,
                winner = excluded.winner, moves = excluded.moves, updated_at = excluded.updated_at""";

    private final Connection connection;

    SqliteRoomWriter(Connection connection) {
        this.connection = connection;
    }

    void write(Room room) {
        try (PreparedStatement statement = connection.prepareStatement(UPSERT)) {
            statement.setString(1, room.code());
            statement.setString(2, nameOf(room, Color.WHITE));
            statement.setString(3, nameOf(room, Color.BLACK));
            statement.setString(4, room.status().name());
            statement.setString(5, room.game().winner().map(Color::name).orElse(null));
            statement.setString(6, MoveNotation.format(room.game().moves()));
            statement.setString(7, Instant.now().toString());
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo guardar la sala " + room.code(), e);
        }
    }

    private String nameOf(Room room, Color color) {
        return room.player(color).map(Player::name).orElse(null);
    }
}