package software.ulpgc.chess.server.infrastructure.adapters.http;

import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

class RoomView {
    private final String code;
    private final String white;
    private final String black;
    private final String status;
    private final String turn;
    private final String winner;
    private final Map<String, String> board = new TreeMap<>();
    private final List<String> moves;

    RoomView(Room room) {
        this.code = room.code();
        this.white = room.player(Color.WHITE).map(Player::name).orElse(null);
        this.black = room.player(Color.BLACK).map(Player::name).orElse(null);
        this.status = room.status().name();
        this.turn = room.game().turn().name();
        this.winner = room.game().winner().map(Color::name).orElse(null);
        room.game().board().pieces().forEach((square, piece) ->
                board.put(square.name(), piece.color() + "_" + piece.type()));
        this.moves = room.game().moves().stream().map(RoomView::text).toList();
    }

    private static String text(Move move) {
        return move.from().name() + "-" + move.to().name() + "-" + move.promotion();
    }
}