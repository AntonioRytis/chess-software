package software.ulpgc.chess.client.architecture.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CurrentRoom {
    private final List<RoomListener> listeners = new ArrayList<>();
    private RoomState state;

    public void addListener(RoomListener listener) {
        listeners.add(listener);
    }

    public Optional<RoomState> state() {
        return Optional.ofNullable(state);
    }

    public void update(RoomState newState) {
        this.state = newState;
        listeners.forEach(listener -> listener.roomChanged(newState));
    }
}