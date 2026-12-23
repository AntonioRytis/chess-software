package software.ulpgc.chess.server.architecture.domain.movement;

import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.board.Board;

public interface PieceMovement {
    boolean allows(Board board, Move move);
}