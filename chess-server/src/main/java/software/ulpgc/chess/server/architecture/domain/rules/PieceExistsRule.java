package software.ulpgc.chess.server.architecture.domain.rules;

import software.ulpgc.chess.server.architecture.domain.Rule;
import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;

import java.util.Optional;

public class PieceExistsRule implements Rule {

    @Override
    public Optional<String> violation(Game game, Move move) {
        if (game.board().pieceAt(move.from()).isPresent()) return Optional.empty();
        return Optional.of("No hay ninguna pieza en " + move.from().name());
    }
}