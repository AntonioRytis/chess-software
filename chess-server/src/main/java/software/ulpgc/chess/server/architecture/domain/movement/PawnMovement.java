package software.ulpgc.chess.server.architecture.domain.movement;

import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.board.Board;
import software.ulpgc.chess.server.architecture.model.board.Color;
import software.ulpgc.chess.server.architecture.model.board.Square;

public class PawnMovement implements PieceMovement {

    @Override
    public boolean allows(Board board, Move move) {
        if (board.pieceAt(move.from()).isEmpty()) return false;
        int forward = forwardOf(board, move);
        return advancesOne(board, move, forward)
                || advancesTwo(board, move, forward)
                || capturesDiagonally(board, move, forward);
    }

    private int forwardOf(Board board, Move move) {
        Color color = board.pieceAt(move.from()).orElseThrow().color();
        return color == Color.WHITE ? 1 : -1;
    }

    private boolean advancesOne(Board board, Move move, int forward) {
        return move.columnDelta() == 0 && move.rowDelta() == forward && isEmpty(board, move.to());
    }

    private boolean advancesTwo(Board board, Move move, int forward) {
        return move.columnDelta() == 0 && move.rowDelta() == 2 * forward
                && isOnStartRow(move, forward)
                && isEmpty(board, new Square(move.from().column(), move.from().row() + forward))
                && isEmpty(board, move.to());
    }

    private boolean capturesDiagonally(Board board, Move move, int forward) {
        return Math.abs(move.columnDelta()) == 1 && move.rowDelta() == forward && !isEmpty(board, move.to());
    }

    private boolean isOnStartRow(Move move, int forward) {
        return move.from().row() == (forward == 1 ? 1 : 6);
    }

    private boolean isEmpty(Board board, Square square) {
        return board.pieceAt(square).isEmpty();
    }
}