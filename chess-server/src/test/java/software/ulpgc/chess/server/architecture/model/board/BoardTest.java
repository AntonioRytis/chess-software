package software.ulpgc.chess.server.architecture.model.board;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BoardTest {

    @Test
    void initialBoardHas32Pieces() {
        assertEquals(32, Board.initial().pieces().size());
    }

    @Test
    void initialBoardHasKingsAndQueensInPlace() {
        Board board = Board.initial();

        assertEquals(Piece.white(PieceType.KING), board.pieceAt(Square.of("e1")).orElseThrow());
        assertEquals(Piece.black(PieceType.QUEEN), board.pieceAt(Square.of("d8")).orElseThrow());
    }

    @Test
    void emptySquareHasNoPiece() {
        assertTrue(Board.initial().pieceAt(Square.of("e4")).isEmpty());
    }

    @Test
    void moveCreatesNewBoardWithPieceMoved() {
        Board before = Board.initial();
        Board after = before.move(Square.of("e2"), Square.of("e4"));

        assertTrue(after.pieceAt(Square.of("e2")).isEmpty());
        assertEquals(Piece.white(PieceType.PAWN), after.pieceAt(Square.of("e4")).orElseThrow());
        assertTrue(before.pieceAt(Square.of("e4")).isEmpty());
    }
}