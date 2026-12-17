package software.ulpgc.chess.server.architecture.model.board;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ColorTest {

    @Test
    void oppositeOfWhiteIsBlack() {
        assertEquals(Color.BLACK, Color.WHITE.opposite());
    }

    @Test
    void oppositeOfBlackIsWhite() {
        assertEquals(Color.WHITE, Color.BLACK.opposite());
    }
}