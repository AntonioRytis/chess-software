package software.ulpgc.chess.client.architecture.model;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public record RoomState(String code, String white, String black, String status,
                        String turn, String winner, Map<String, String> board, List<String> moves) {

    public Optional<String> pieceAt(String square) {
        return Optional.ofNullable(board.get(square));
    }

    public boolean isWaitingForOpponent() {
        return "WAITING_FOR_OPPONENT".equals(status);
    }

    public boolean isFinished() {
        return "FINISHED".equals(status);
    }

    public Optional<String> colorOf(String player) {
        if (player.equals(white)) return Optional.of("WHITE");
        if (player.equals(black)) return Optional.of("BLACK");
        return Optional.empty();
    }

    public boolean isTurnOf(String player) {
        return colorOf(player).map(turn::equals).orElse(false);
    }
}