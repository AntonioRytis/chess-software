package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.CurrentRoom;
import software.ulpgc.chess.client.architecture.model.Move;
import software.ulpgc.chess.client.architecture.model.RoomState;
import software.ulpgc.chess.client.architecture.model.Seat;
import software.ulpgc.chess.client.architecture.ports.ChessService;

import java.util.Optional;

public class MoveController {
    private final ChessService service;
    private final CurrentRoom current;
    private final GameController game;
    private final RoomUpdater updater;
    private final MoveSelector selector = new MoveSelector();

    public MoveController(ChessService service, CurrentRoom current, GameController game) {
        this.service = service;
        this.current = current;
        this.game = game;
        this.updater = new RoomUpdater(current);
    }

    public void click(String square) {
        Optional<Seat> seat = game.seat();
        Optional<RoomState> room = current.state();
        if (seat.isEmpty() || room.isEmpty()) return;
        selector.click(square).ifPresent(move -> send(seat.get(), PromotionDialog.complete(move, room.get())));
    }

    public String selected() {
        return selector.selected().orElse("");
    }

    private void send(Seat seat, Move move) {
        updater.update(() -> service.move(seat, move));
    }
}