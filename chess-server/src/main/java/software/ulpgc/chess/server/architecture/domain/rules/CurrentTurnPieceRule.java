package software.ulpgc.chess.server.architecture.domain.rules;

import software.ulpgc.chess.server.architecture.domain.Rule;
import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;

import java.util.Optional;

public class CurrentTurnPieceRule implements Rule {

    @Override
    public Optional<String> violation(Game game, Move move) {
        boolean ownPiece = game.board().pieceAt(move.from())
                .map(piece -> piece.belongsTo(game.turn()))
                .orElse(true);
        return ownPiece ? Optional.empty() : Optional.of("Esa pieza no es del color que tiene el turno");
    }
}