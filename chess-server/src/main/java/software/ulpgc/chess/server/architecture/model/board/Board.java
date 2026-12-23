package software.ulpgc.chess.server.architecture.model.board;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static software.ulpgc.chess.server.architecture.model.board.PieceType.*;

public record Board(Map<Square, Piece> pieces) {

    private static final PieceType[] BACK_RANK = {ROOK, KNIGHT, BISHOP, QUEEN, KING, BISHOP, KNIGHT, ROOK};

    public Board {
        pieces = Map.copyOf(pieces);
    }

    public static Board initial() {
        Map<Square, Piece> pieces = new HashMap<>();
        for (int column = 0; column < 8; column++) {
            pieces.put(new Square(column, 0), Piece.white(BACK_RANK[column]));
            pieces.put(new Square(column, 1), Piece.white(PAWN));
            pieces.put(new Square(column, 6), Piece.black(PAWN));
            pieces.put(new Square(column, 7), Piece.black(BACK_RANK[column]));
        }
        return new Board(pieces);
    }

    public Optional<Piece> pieceAt(Square square) {
        return Optional.ofNullable(pieces.get(square));
    }

    public boolean has(Square square, PieceType type) {
        return pieceAt(square).map(piece -> piece.is(type)).orElse(false);
    }

    public Board move(Square from, Square to) {
        Map<Square, Piece> next = new HashMap<>(pieces);
        next.put(to, next.remove(from));
        return new Board(next);
    }

    public Board place(Square square, Piece piece) {
        Map<Square, Piece> next = new HashMap<>(pieces);
        next.put(square, piece);
        return new Board(next);
    }
}