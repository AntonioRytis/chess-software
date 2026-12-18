package software.ulpgc.chess.server.architecture.model;

import software.ulpgc.chess.server.architecture.model.board.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class Game {
    private final List<Move> moves = new ArrayList<>();
    private Board board;
    private Color turn = Color.WHITE;
    private Color winner;

    public Game() { this(Board.initial()); }

    public Game(Board board) { this.board = board; }

    public Board board() { return board; }

    public Color turn() { return turn; }

    public List<Move> moves() { return List.copyOf(moves); }

    public Optional<Color> winner() { return Optional.ofNullable(winner); }

    public boolean isOver() { return winner != null; }

    public void play(Move move) {
        if (capturesKing(move)) winner = turn;
        board = board.move(move.from(), move.to());
        if (promotes(move)) board = board.place(move.to(), new Piece(turn, move.promotion().pieceType()));
        moves.add(move);
        turn = turn.opposite();
    }

    public void resign(Color color) { winner = color.opposite(); }

    private boolean capturesKing(Move move) {
        return board.pieceAt(move.to()).map(piece -> piece.is(PieceType.KING)).orElse(false);
    }

    private boolean promotes(Move move) {
        return move.to().isLastRow() && board.pieceAt(move.to()).map(piece -> piece.is(PieceType.PAWN)).orElse(false);
    }
}