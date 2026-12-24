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
    private final MoveSelector selector = new MoveSelector();
    private Seat seat;

    public GameController(ChessService service, CurrentRoom current) {
        this.service = service;
        this.current = current;
        this.updater = new RoomUpdater(current);
    }

    public void create(String player, String color) {
        updater.update(() -> service.create(player, color)).ifPresent(room -> sitAt(new Seat(room.code(), player), room));
    }

    public void join(Seat newSeat) {
        updater.update(() -> service.join(newSeat)).ifPresent(room -> sitAt(newSeat, room));
    }

    public void resign() {
        if (seat != null) updater.update(() -> service.resign(seat));
    }

    public void refresh() {
        if (seat != null) updater.updateQuietly(() -> service.room(seat.roomCode()));
    }

    public void click(String square) {
        if (seat == null) return;
        current.state().ifPresent(room -> selector.click(square)
                .ifPresent(move -> updater.update(() -> service.move(seat, PromotionDialog.complete(move, room)))));
    }

    public String selected() {
        return selector.selected().orElse("");
    }

    public Optional<Seat> seat() {
        return Optional.ofNullable(seat);
    }

    private void sitAt(Seat newSeat, RoomState room) {
        seat = newSeat;
        current.update(room);
    }
}