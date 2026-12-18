package software.ulpgc.chess.server.architecture.domain.rules;

import software.ulpgc.chess.server.architecture.domain.Rule;
import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.board.Square;

import java.util.Optional;

public class PathClearRule implements Rule {

    @Override
    public Optional<String> violation(Game game, Move move) {
        if (!isStraightOrDiagonal(move)) return Optional.empty();
        int columnStep = Integer.signum(move.columnDelta());
        int rowStep = Integer.signum(move.rowDelta());
        int steps = Math.max(Math.abs(move.columnDelta()), Math.abs(move.rowDelta()));
        for (int i = 1; i < steps; i++) {
            Square square = new Square(move.from().column() + i * columnStep, move.from().row() + i * rowStep);
            if (game.board().pieceAt(square).isPresent()) return Optional.of("Hay piezas en medio del camino");
        }
        return Optional.empty();
    }

    private boolean isStraightOrDiagonal(Move move) {
        int columns = Math.abs(move.columnDelta());
        int rows = Math.abs(move.rowDelta());
        return columns == 0 || rows == 0 || columns == rows;
    }
}