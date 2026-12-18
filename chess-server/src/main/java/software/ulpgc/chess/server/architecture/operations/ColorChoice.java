package software.ulpgc.chess.server.architecture.operations;

import software.ulpgc.chess.server.architecture.model.board.Color;
import software.ulpgc.chess.server.architecture.ports.ColorAssigner;

public enum ColorChoice {
    WHITE, BLACK, RANDOM;

    public Color resolve(ColorAssigner assigner) {
        return switch (this) {
            case WHITE -> Color.WHITE;
            case BLACK -> Color.BLACK;
            case RANDOM -> assigner.assign();
        };
    }
}