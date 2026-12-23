package software.ulpgc.chess.server.architecture.domain.rules;

import software.ulpgc.chess.server.architecture.domain.Rule;
import software.ulpgc.chess.server.architecture.domain.movement.*;
import software.ulpgc.chess.server.architecture.model.Game;
import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.board.PieceType;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public class PieceMovementRule implements Rule {
    private final Map<PieceType, PieceMovement> movements = new EnumMap<>(Map.of(
            PieceType.PAWN, new PawnMovement(),
            PieceType.KNIGHT, new KnightMovement(),
            PieceType.BISHOP, new BishopMovement(),
            PieceType.ROOK, new RookMovement(),
            PieceType.QUEEN, new QueenMovement(),
            PieceType.KING, new KingMovement()));

    @Override
    public Optional<String> violation(Game game, Move move) {
        boolean allowed = game.board().pieceAt(move.from())
                .map(piece -> movements.get(piece.type()).allows(game.board(), move))
                .orElse(true);
        return allowed ? Optional.empty() : Optional.of("Esa pieza no puede moverse así");
    }
}