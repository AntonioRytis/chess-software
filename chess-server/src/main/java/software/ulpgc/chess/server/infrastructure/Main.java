package software.ulpgc.chess.server.infrastructure;

import io.javalin.Javalin;
import software.ulpgc.chess.server.architecture.ports.RoomStore;
import software.ulpgc.chess.server.infrastructure.adapters.http.ChessServer;
import software.ulpgc.chess.server.infrastructure.adapters.persistence.SqliteRoomStore;

import java.io.File;

public class Main {

    public static void main(String[] args) {
        int port = Integer.parseInt(setting("CHESS_PORT", "7070"));
        int maxActiveRooms = Integer.parseInt(setting("CHESS_MAX_ROOMS", "50"));
        RoomStore store = SqliteRoomStore.createWith(new File(setting("CHESS_DB", "chess.db")));
        Javalin server = new ChessServer(store, maxActiveRooms).start(port);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop();
            store.close();
        }));
    }

    private static String setting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}