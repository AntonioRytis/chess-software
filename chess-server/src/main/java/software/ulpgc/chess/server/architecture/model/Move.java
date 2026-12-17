package software.ulpgc.chess.server.architecture.model;

import software.ulpgc.chess.server.architecture.model.board.PieceType;
import software.ulpgc.chess.server.architecture.model.board.Square;

public record Move(Square from, Square to, PieceType promotion) {

    public Move {
        if (promotion == null) promotion = PieceType.QUEEN;
    }

    public static Move of(String from, String to) {
        return new Move(Square.of(from), Square.of(to), null);
    }

    public static Move of(String from, String to, PieceType promotion) {
        return new Move(Square.of(from), Square.of(to), promotion);
    }
}