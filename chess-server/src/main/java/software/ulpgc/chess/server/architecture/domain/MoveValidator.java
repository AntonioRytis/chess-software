package software.ulpgc.chess.server.architecture.domain;

import software.ulpgc.chess.server.architecture.domain.rules.NoFriendlyCaptureRule;
import software.ulpgc.chess.server.architecture.domain.rules.PieceExistsRule;
import software.ulpgc.chess.server.architecture.domain.rules.TurnRule;
import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;

import java.util.List;
import java.util.Optional;

public class MoveValidator {
    private final List<Rule> rules;

    public MoveValidator(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    public static MoveValidator standard() {
        return new MoveValidator(List.of(new PieceExistsRule(), new TurnRule(), new NoFriendlyCaptureRule()));
    }

    public Optional<String> firstViolation(Game game, Move move) {
        return rules.stream()
                .map(rule -> rule.violation(game, move))
                .flatMap(Optional::stream)
                .findFirst();
    }
}