package software.ulpgc.chess.server.architecture.model.board;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PieceTest {

    @Test
    void whiteKnightIsWhiteAndKnight() {
        Piece piece = Piece.white(PieceType.KNIGHT);

        assertTrue(piece.belongsTo(Color.WHITE));
        assertTrue(piece.is(PieceType.KNIGHT));
    }

    @Test
    void blackPawnIsNotWhite() {
        Piece piece = Piece.black(PieceType.PAWN);

        assertFalse(piece.belongsTo(Color.WHITE));
    }

    @Test
    void twoBlackPawnsAreEqual() {
        assertEquals(Piece.black(PieceType.PAWN), Piece.black(PieceType.PAWN));
    }
}