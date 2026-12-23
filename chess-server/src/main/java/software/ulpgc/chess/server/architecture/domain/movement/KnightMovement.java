package software.ulpgc.chess.server.architecture.domain.movement;

import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.board.Board;

public class KnightMovement implements PieceMovement {

    @Override
    public boolean allows(Board board, Move move) {
        int columns = Math.abs(move.columnDelta());
        int rows = Math.abs(move.rowDelta());
        return columns * rows == 2;
    }
}