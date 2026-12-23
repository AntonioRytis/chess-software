package software.ulpgc.chess.client.infrastructure.adapters.http;

import com.google.gson.Gson;
import software.ulpgc.chess.client.architecture.model.Move;
import software.ulpgc.chess.client.architecture.model.RoomState;
import software.ulpgc.chess.client.architecture.model.Seat;
import software.ulpgc.chess.client.architecture.ports.ChessService;

import java.net.URLEncoder;
import java.util.List;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;

public class HttpChessService implements ChessService {
    private static final Gson GSON = new Gson();
    private final ServerConnection connection;

    public HttpChessService(ServerConnection connection) {
        this.connection = connection;
    }

    @Override
    public List<RoomState> waitingRooms() {
        return List.of(ResponseReader.read(connection.get("/rooms"), RoomState[].class));
    }

    @Override
    public RoomState create(String player, String color) {
        return send("/rooms", Map.of("player", player, "color", color));
    }

    @Override
    public RoomState room(String code) {
        return ResponseReader.read(connection.get(pathOf(code, "")), RoomState.class);
    }

    @Override
    public RoomState join(Seat seat) {
        return send(pathOf(seat.roomCode(), "/join"), Map.of("player", seat.player()));
    }

    @Override
    public RoomState move(Seat seat, Move move) {
        return send(pathOf(seat.roomCode(), "/moves"), Map.of("player", seat.player(),
                "from", move.from(), "to", move.to(), "promotion", move.promotion()));
    }

    @Override
    public RoomState resign(Seat seat) {
        return send(pathOf(seat.roomCode(), "/resign"), Map.of("player", seat.player()));
    }

    private RoomState send(String path, Map<String, String> body) {
        return ResponseReader.read(connection.post(path, GSON.toJson(body)), RoomState.class);
    }

    private static String pathOf(String code, String action) {
        return "/rooms/" + URLEncoder.encode(code.trim(), UTF_8) + action;
    }
}