package software.ulpgc.chess.server.architecture.model;

import software.ulpgc.chess.server.architecture.model.board.Board;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class GameReplay implements Iterator<Board> {
    private final Game game;
    private final Iterator<Move> moves;
    private boolean started = false;

    public GameReplay(Board start, List<Move> moves) {
        this.game = new Game(start);
        this.moves = moves.iterator();
    }

    @Override
    public boolean hasNext() {
        return !started || moves.hasNext();
    }

    @Override
    public Board next() {
        if (!hasNext()) throw new NoSuchElementException("No hay más posiciones");
        if (started) game.play(moves.next());
        started = true;
        return game.board();
    }
}