package software.ulpgc.chess.server.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;

import static org.junit.jupiter.api.Assertions.*;

class NoFriendlyCaptureRuleTest {

    private final NoFriendlyCaptureRule rule = new NoFriendlyCaptureRule();

    @Test
    void allowsMovingToAnEmptySquare() {
        assertTrue(rule.violation(new Game(), Move.of("g1", "f3")).isEmpty());
    }

    @Test
    void rejectsCapturingOwnPiece() {
        assertEquals("No puedes capturar tus propias piezas",
                rule.violation(new Game(), Move.of("g1", "e2")).orElseThrow());
    }
}