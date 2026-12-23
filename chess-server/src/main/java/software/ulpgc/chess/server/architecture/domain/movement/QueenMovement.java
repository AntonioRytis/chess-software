package software.ulpgc.chess.server.architecture.domain.movement;

import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.board.Board;

public class QueenMovement implements PieceMovement {
    private final PieceMovement rook = new RookMovement();
    private final PieceMovement bishop = new BishopMovement();

    @Override
    public boolean allows(Board board, Move move) {
        return rook.allows(board, move) || bishop.allows(board, move);
    }
}