package software.ulpgc.chess.client.infrastructure;

import software.ulpgc.chess.client.architecture.ports.ChessService;
import software.ulpgc.chess.client.infrastructure.adapters.http.HttpChessService;
import software.ulpgc.chess.client.infrastructure.adapters.http.ServerConnection;
import software.ulpgc.chess.client.infrastructure.adapters.swing.ChessWindow;

import javax.swing.SwingUtilities;
import java.net.URI;

public class Main {
    public static void main(String[] args) {
        URI server = URI.create(setting("CHESS_SERVER", "http://localhost:7070"));
        ChessService service = new HttpChessService(new ServerConnection(server));
        SwingUtilities.invokeLater(() -> new ChessWindow(service).setVisible(true));
    }

    private static String setting(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}