package software.ulpgc.chess.server.architecture.domain.rules;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;

import static org.junit.jupiter.api.Assertions.*;

class CurrentTurnPieceRuleTest {

    private final CurrentTurnPieceRule rule = new CurrentTurnPieceRule();

    @Test
    void whiteCanMoveWhitePiecesOnItsTurn() {
        assertTrue(rule.violation(new Game(), Move.of("e2", "e4")).isEmpty());
    }

    @Test
    void whiteCannotMoveBlackPieces() {
        assertTrue(rule.violation(new Game(), Move.of("e7", "e5")).isPresent());
    }

    @Test
    void blackCanMoveAfterWhite() {
        Game game = new Game();
        game.play(Move.of("e2", "e4"));

        assertTrue(rule.violation(game, Move.of("e7", "e5")).isEmpty());
    }
}