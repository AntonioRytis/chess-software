package software.ulpgc.chess.server.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MoveValidatorTest {

    private final MoveValidator validator = MoveValidator.standard();

    @Test
    void validMoveHasNoViolation() {
        assertTrue(validator.firstViolation(new Game(), Move.of("e2", "e4")).isEmpty());
    }

    @Test
    void returnsTheFirstViolation() {
        assertEquals("No hay ninguna pieza en e4",
                validator.firstViolation(new Game(), Move.of("e4", "e5")).orElseThrow());
    }

    @Test
    void appliesAnyRuleItReceives() {
        Rule alwaysFails = (game, move) -> Optional.of("Regla de prueba");
        MoveValidator custom = new MoveValidator(List.of(alwaysFails));

        assertEquals("Regla de prueba", custom.firstViolation(new Game(), Move.of("e2", "e4")).orElseThrow());
    }

    @Test
    void knightCanJumpOverPieces() {
        assertTrue(validator.firstViolation(new Game(), Move.of("g1", "f3")).isEmpty());
    }

    @Test
    void rejectsMovesThatThePieceCannotDo() {
        assertEquals("Esa pieza no puede moverse así",
                validator.firstViolation(new Game(), Move.of("e2", "e5")).orElseThrow());
    }

    @Test
    void rookCannotJumpOverPieces() {
        assertEquals("Hay piezas en medio del camino",
                validator.firstViolation(new Game(), Move.of("a1", "a3")).orElseThrow());
    }

    @Test
    void bishopCanMoveWhenThePathIsClear() {
        Game game = new Game();
        game.play(Move.of("e2", "e4"));
        game.play(Move.of("e7", "e5"));

        assertTrue(validator.firstViolation(game, Move.of("f1", "c4")).isEmpty());
    }
}