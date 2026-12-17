package software.ulpgc.chess.server.architecture.model.board;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SquareTest {

    @Test
    void createsSquareFromName() {
        Square square = Square.of("e4");

        assertEquals(4, square.column());
        assertEquals(3, square.row());
    }

    @Test
    void returnsItsName() {
        assertEquals("e4", Square.of("e4").name());
        assertEquals("a1", Square.of("a1").name());
        assertEquals("h8", Square.of("h8").name());
    }

    @Test
    void rejectsSquaresOutsideTheBoard() {
        assertThrows(IllegalArgumentException.class, () -> Square.of("z9"));
        assertThrows(IllegalArgumentException.class, () -> Square.of("e"));
    }
}