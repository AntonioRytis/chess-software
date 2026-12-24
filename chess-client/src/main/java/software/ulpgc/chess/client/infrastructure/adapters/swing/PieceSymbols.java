package software.ulpgc.chess.client.infrastructure.adapters.swing;

import java.util.Map;

final class PieceSymbols {
    private static final Map<String, String> SYMBOLS = Map.of(
            "KING", "♚", "QUEEN", "♛", "ROOK", "♜",
            "BISHOP", "♝", "KNIGHT", "♞", "PAWN", "♟");

    private PieceSymbols() {
    }

    static String of(String piece) {
        return SYMBOLS.getOrDefault(piece.substring(piece.indexOf('_') + 1), "");
    }
}