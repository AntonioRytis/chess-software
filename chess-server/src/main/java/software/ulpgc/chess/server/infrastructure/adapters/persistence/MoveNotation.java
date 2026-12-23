package software.ulpgc.chess.server.infrastructure.adapters.persistence;

import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.Promotion;
import software.ulpgc.chess.server.architecture.model.board.Square;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

class MoveNotation {

    private MoveNotation() {}

    static String format(List<Move> moves) {
        return moves.stream().map(MoveNotation::formatMove).collect(Collectors.joining(","));
    }

    static List<Move> parse(String text) {
        if (text == null || text.isBlank()) return List.of();
        return Arrays.stream(text.split(",")).map(MoveNotation::parseMove).toList();
    }

    private static String formatMove(Move move) {
        return move.from().name() + "-" + move.to().name() + "-" + move.promotion().name();
    }

    private static Move parseMove(String text) {
        String[] parts = text.split("-");
        return new Move(Square.of(parts[0]), Square.of(parts[1]), Promotion.valueOf(parts[2]));
    }
}