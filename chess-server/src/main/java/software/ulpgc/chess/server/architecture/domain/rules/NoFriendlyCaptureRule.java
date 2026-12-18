package software.ulpgc.chess.server.architecture.domain.rules;

import software.ulpgc.chess.server.architecture.domain.Rule;
import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;

import java.util.Optional;

public class NoFriendlyCaptureRule implements Rule {

    @Override
    public Optional<String> violation(Game game, Move move) {
        boolean friendlyTarget = game.board().pieceAt(move.to())
                .map(piece -> piece.belongsTo(game.turn()))
                .orElse(false);
        return friendlyTarget ? Optional.of("No puedes capturar tus propias piezas") : Optional.empty();
    }
}