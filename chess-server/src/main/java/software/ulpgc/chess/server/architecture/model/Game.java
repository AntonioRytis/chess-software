package software.ulpgc.chess.server.architecture.model;

import software.ulpgc.chess.server.architecture.model.board.*;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

public class Game implements Iterable<Board> {
    private final List<Move> moves = new ArrayList<>();
    private final Board start;
    private Board board;
    private Color turn = Color.WHITE;
    private Color winner;

    public Game() { this(Board.initial()); }

    public Game(Board start) {
        this.start = start;
        this.board = start;
    }

    public Board board() { return board; }

    public Color turn() { return turn; }

    public List<Move> moves() { return List.copyOf(moves); }

    public Optional<Color> winner() { return Optional.ofNullable(winner); }

    public boolean isOver() { return winner != null; }

    public Game play(Move move) {
        if (board.has(move.to(), PieceType.KING)) winner = turn;
        board = board.move(move.from(), move.to());
        if (move.to().isLastRow() && board.has(move.to(), PieceType.PAWN))
            board = board.place(move.to(), new Piece(turn, move.promotion().pieceType()));
        moves.add(move);
        turn = turn.opposite();
        return this;
    }

    public void resign(Color color) { winner = color.opposite(); }

    @Override
    public Iterator<Board> iterator() { return new GameReplay(start, moves()); }
}