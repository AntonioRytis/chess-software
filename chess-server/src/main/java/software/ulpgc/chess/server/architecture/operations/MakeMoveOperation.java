package software.ulpgc.chess.server.architecture.operations;

import software.ulpgc.chess.server.architecture.domain.MoveValidator;
import software.ulpgc.chess.server.architecture.model.GameStatus;
import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;
import software.ulpgc.chess.server.architecture.ports.RoomStore;

public class MakeMoveOperation implements Operation<MakeMoveOperation.Request, Room> {

    public record Request(String code, String playerName, Move move) {}

    private final RoomStore store;
    private final MoveValidator validator;

    public MakeMoveOperation(RoomStore store, MoveValidator validator) {
        this.store = store;
        this.validator = validator;
    }

    @Override
    public Room execute(Request request) {
        Room room = store.require(request.code());
        checkCanMove(room, new Player(request.playerName()));
        validator.firstViolation(room.game(), request.move()).ifPresent(error -> {
            throw new IllegalArgumentException(error);
        });
        room.game().play(request.move());
        store.save(room);
        return room;
    }

    private void checkCanMove(Room room, Player player) {
        if (room.status() != GameStatus.IN_PROGRESS) throw new IllegalStateException("La partida no está en juego");
        Color color = room.colorOf(player).orElseThrow(() -> new IllegalStateException("No juegas en esta sala"));
        if (color != room.game().turn()) throw new IllegalStateException("No es tu turno");
    }
}