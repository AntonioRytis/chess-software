package software.ulpgc.chess.server.architecture.model.board;

public record Piece(Color color, PieceType type) {

    public static Piece white(PieceType type) {
        return new Piece(Color.WHITE, type);
    }

    public static Piece black(PieceType type) {
        return new Piece(Color.BLACK, type);
    }

    public boolean is(PieceType type) {
        return this.type == type;
    }

    public boolean belongsTo(Color color) {
        return this.color == color;
    }
}