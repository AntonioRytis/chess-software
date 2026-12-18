package software.ulpgc.chess.server.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;

import static org.junit.jupiter.api.Assertions.*;

class PieceExistsRuleTest {

    private final PieceExistsRule rule = new PieceExistsRule();

    @Test
    void allowsMovingFromASquareWithAPiece() {
        assertTrue(rule.violation(new Game(), Move.of("e2", "e4")).isEmpty());
    }

    @Test
    void rejectsMovingFromAnEmptySquare() {
        assertEquals("No hay ninguna pieza en e4",
                rule.violation(new Game(), Move.of("e4", "e5")).orElseThrow());
    }
}