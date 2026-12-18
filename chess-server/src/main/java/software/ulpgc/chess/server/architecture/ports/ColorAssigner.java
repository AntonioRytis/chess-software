package software.ulpgc.chess.server.architecture.ports;

import software.ulpgc.chess.server.architecture.model.board.Color;

public interface ColorAssigner {
    Color assign();
}