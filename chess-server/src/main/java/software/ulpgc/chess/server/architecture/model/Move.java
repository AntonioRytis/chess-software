package software.ulpgc.chess.server.architecture.model;

import software.ulpgc.chess.server.architecture.model.board.Square;

public record Move(Square from, Square to, Promotion promotion) {

    public Move {
        if (promotion == null) promotion = Promotion.QUEEN;
    }

    public static Move of(String from, String to) {
        return new Move(Square.of(from), Square.of(to), null);
    }

    public static Move of(String from, String to, Promotion promotion) {
        return new Move(Square.of(from), Square.of(to), promotion);
    }

    public int columnDelta() {
        return to.column() - from.column();
    }

    public int rowDelta() {
        return to.row() - from.row();
    }
}