package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.CurrentRoom;
import software.ulpgc.chess.client.architecture.model.RoomState;
import software.ulpgc.chess.client.architecture.model.Seat;
import software.ulpgc.chess.client.architecture.ports.ChessService;

import java.util.Optional;

public class GameController {
    private final ChessService service;
    private final CurrentRoom current;
    private final RoomUpdater updater;
    private Seat seat;
    private String code;

    public GameController(ChessService service, CurrentRoom current) {
        this.service = service;
        this.current = current;
        this.updater = new RoomUpdater(current);
    }

    public void create(String player, String color) {
        updater.update(() -> service.create(player, color)).ifPresent(room -> show(new Seat(room.code(), player), room));
    }

    public void join(Seat newSeat) {
        updater.update(() -> service.join(newSeat)).ifPresent(room -> show(newSeat, room));
    }

    public void watch(String roomCode) {
        updater.update(() -> service.room(roomCode)).ifPresent(room -> show(null, room));
    }

    public void resign() {
        if (seat != null) updater.update(() -> service.resign(seat));
    }

    public void refresh() {
        if (code != null) updater.updateQuietly(() -> service.room(code));
    }

    public Optional<Seat> seat() {
        return Optional.ofNullable(seat);
    }

    private void show(Seat newSeat, RoomState room) {
        seat = newSeat;
        code = room.code();
        current.update(room);
    }
}