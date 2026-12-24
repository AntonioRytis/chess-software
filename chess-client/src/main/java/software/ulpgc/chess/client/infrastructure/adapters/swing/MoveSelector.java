package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.Move;

import java.util.Optional;

public class MoveSelector {
    private String from;

    public Optional<Move> click(String square) {
        if (from == null) return select(square);
        if (from.equals(square)) return clear();
        Move move = Move.of(from, square);
        from = null;
        return Optional.of(move);
    }

    public Optional<String> selected() {
        return Optional.ofNullable(from);
    }

    public Optional<Move> clear() {
        from = null;
        return Optional.empty();
    }

    private Optional<Move> select(String square) {
        from = square;
        return Optional.empty();
    }
}