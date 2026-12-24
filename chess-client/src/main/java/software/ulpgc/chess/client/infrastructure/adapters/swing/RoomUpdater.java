package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.CurrentRoom;
import software.ulpgc.chess.client.architecture.model.RoomState;
import software.ulpgc.chess.client.architecture.ports.ChessServiceException;

import java.util.Optional;
import java.util.function.Supplier;

class RoomUpdater {
    private final CurrentRoom current;

    RoomUpdater(CurrentRoom current) {
        this.current = current;
    }

    Optional<RoomState> update(Supplier<RoomState> request) {
        try {
            return Optional.of(apply(request));
        } catch (ChessServiceException error) {
            ErrorDialog.show(error);
            return Optional.empty();
        }
    }

    void updateQuietly(Supplier<RoomState> request) {
        try {
            apply(request);
        } catch (ChessServiceException ignored) {
        }
    }

    private RoomState apply(Supplier<RoomState> request) {
        RoomState room = request.get();
        current.update(room);
        return room;
    }
}