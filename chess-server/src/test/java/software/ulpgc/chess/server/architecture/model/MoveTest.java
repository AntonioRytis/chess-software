package software.ulpgc.chess.server.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.board.PieceType;
import software.ulpgc.chess.server.architecture.model.board.Square;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MoveTest {

    @Test
    void createsMoveFromSquareNames() {
        Move move = Move.of("e2", "e4");

        assertEquals(Square.of("e2"), move.from());
        assertEquals(Square.of("e4"), move.to());
    }

    @Test
    void promotesToQueenByDefault() {
        assertEquals(Promotion.QUEEN, Move.of("e7", "e8").promotion());
    }

    @Test
    void keepsChosenPromotion() {
        assertEquals(Promotion.KNIGHT, Move.of("e7", "e8", Promotion.KNIGHT).promotion());
    }

    @Test
    void promotionKnowsItsPieceType() {
        assertEquals(PieceType.KNIGHT, Promotion.KNIGHT.pieceType());
    }
}