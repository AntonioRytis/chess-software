package software.ulpgc.chess.server.architecture.domain.movement;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.board.Board;
import software.ulpgc.chess.server.architecture.model.board.Piece;
import software.ulpgc.chess.server.architecture.model.board.PieceType;
import software.ulpgc.chess.server.architecture.model.board.Square;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PieceMovementTest {

    private final Board initial = Board.initial();

    @Test
    void knightMovesInL() {
        PieceMovement knight = new KnightMovement();

        assertTrue(knight.allows(initial, Move.of("g1", "f3")));
        assertTrue(knight.allows(initial, Move.of("d4", "e6")));
        assertFalse(knight.allows(initial, Move.of("g1", "g3")));
    }

    @Test
    void kingMovesOneSquare() {
        PieceMovement king = new KingMovement();

        assertTrue(king.allows(initial, Move.of("e4", "e5")));
        assertTrue(king.allows(initial, Move.of("e4", "f5")));
        assertFalse(king.allows(initial, Move.of("e4", "e6")));
    }

    @Test
    void rookMovesInStraightLine() {
        PieceMovement rook = new RookMovement();

        assertTrue(rook.allows(initial, Move.of("a1", "a5")));
        assertTrue(rook.allows(initial, Move.of("a1", "h1")));
        assertFalse(rook.allows(initial, Move.of("a1", "b2")));
    }

    @Test
    void bishopMovesInDiagonal() {
        PieceMovement bishop = new BishopMovement();

        assertTrue(bishop.allows(initial, Move.of("c1", "f4")));
        assertFalse(bishop.allows(initial, Move.of("c1", "c4")));
    }

    @Test
    void queenMovesInStraightLineOrDiagonal() {
        PieceMovement queen = new QueenMovement();

        assertTrue(queen.allows(initial, Move.of("d1", "d5")));
        assertTrue(queen.allows(initial, Move.of("d1", "h5")));
        assertFalse(queen.allows(initial, Move.of("d1", "e3")));
    }

    @Test
    void pawnMovesForwardOneOrTwoFromStart() {
        PieceMovement pawn = new PawnMovement();

        assertTrue(pawn.allows(initial, Move.of("e2", "e3")));
        assertTrue(pawn.allows(initial, Move.of("e2", "e4")));
        assertTrue(pawn.allows(initial, Move.of("e7", "e5")));
        assertFalse(pawn.allows(initial, Move.of("e2", "e5")));
    }

    @Test
    void pawnCapturesOnlyInDiagonal() {
        PieceMovement pawn = new PawnMovement();
        Board board = new Board(Map.of(
                Square.of("e4"), Piece.white(PieceType.PAWN),
                Square.of("d5"), Piece.black(PieceType.PAWN),
                Square.of("e5"), Piece.black(PieceType.PAWN)));

        assertTrue(pawn.allows(board, Move.of("e4", "d5")));
        assertFalse(pawn.allows(board, Move.of("e4", "f5")));
        assertFalse(pawn.allows(board, Move.of("e4", "e5")));
        assertFalse(pawn.allows(board, Move.of("e4", "e3")));
    }
}