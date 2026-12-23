package software.ulpgc.chess.server.infrastructure.adapters.random;

import software.ulpgc.chess.server.architecture.model.board.Color;
import software.ulpgc.chess.server.architecture.ports.ColorAssigner;

import java.util.Random;

public class RandomColorAssigner implements ColorAssigner {
    private final Random random = new Random();

    @Override
    public Color assign() {
        return random.nextBoolean() ? Color.WHITE : Color.BLACK;
    }
}