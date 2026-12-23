package software.ulpgc.chess.server.infrastructure.adapters.persistence;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

class SqliteSchema {
    private static final String CREATE_ROOMS = """
            CREATE TABLE IF NOT EXISTS rooms (
                code TEXT PRIMARY KEY,
                white TEXT,
                black TEXT,
                status TEXT NOT NULL,
                winner TEXT,
                moves TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )""";

    private SqliteSchema() {}

    static void create(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(CREATE_ROOMS);
        }
    }
}