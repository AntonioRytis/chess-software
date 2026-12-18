package software.ulpgc.chess.server.architecture.model;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.board.*;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    @Test
    void whiteStarts() {
        assertEquals(Color.WHITE, new Game().turn());
    }

    @Test
    void playingChangesTurnAndRecordsMove() {
        Game game = new Game();
        game.play(Move.of("e2", "e4"));

        assertEquals(Color.BLACK, game.turn());
        assertEquals(1, game.moves().size());
        assertTrue(game.board().pieceAt(Square.of("e4")).isPresent());
    }

    @Test
    void capturingTheKingWinsTheGame() {
        Board board = new Board(Map.of(
                Square.of("e1"), Piece.white(PieceType.QUEEN),
                Square.of("e8"), Piece.black(PieceType.KING)));
        Game game = new Game(board);

        game.play(Move.of("e1", "e8"));

        assertTrue(game.isOver());
        assertEquals(Color.WHITE, game.winner().orElseThrow());
    }

    @Test
    void resigningGivesTheWinToTheOpponent() {
        Game game = new Game();
        game.resign(Color.WHITE);

        assertEquals(Color.BLACK, game.winner().orElseThrow());
    }

    @Test
    void pawnPromotesToQueenByDefault() {
        Game game = new Game(new Board(Map.of(Square.of("e7"), Piece.white(PieceType.PAWN))));

        game.play(Move.of("e7", "e8"));

        assertEquals(Piece.white(PieceType.QUEEN), game.board().pieceAt(Square.of("e8")).orElseThrow());
    }

    @Test
    void pawnPromotesToTheChosenPiece() {
        Game game = new Game(new Board(Map.of(Square.of("e7"), Piece.white(PieceType.PAWN))));

        game.play(Move.of("e7", "e8", Promotion.KNIGHT));

        assertEquals(Piece.white(PieceType.KNIGHT), game.board().pieceAt(Square.of("e8")).orElseThrow());
    }
}