package software.ulpgc.chess.server.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.Promotion;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MoveNotationTest {

    private final List<Move> moves = List.of(Move.of("e2", "e4"), Move.of("e7", "e8", Promotion.KNIGHT));

    @Test
    void formatsMovesAsText() {
        assertEquals("e2-e4-QUEEN,e7-e8-KNIGHT", MoveNotation.format(moves));
    }

    @Test
    void parsesTheTextBackIntoMoves() {
        assertEquals(moves, MoveNotation.parse("e2-e4-QUEEN,e7-e8-KNIGHT"));
    }

    @Test
    void emptyTextMeansNoMoves() {
        assertTrue(MoveNotation.parse("").isEmpty());
    }
}