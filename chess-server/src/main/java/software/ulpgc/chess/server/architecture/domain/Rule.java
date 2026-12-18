package software.ulpgc.chess.server.architecture.domain;

import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;

import java.util.Optional;

public interface Rule {
    Optional<String> violation(Game game, Move move);
}