package software.ulpgc.chess.server.architecture.operations;

import software.ulpgc.chess.server.architecture.model.GameStatus;
import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.model.board.Color;
import software.ulpgc.chess.server.architecture.ports.RoomStore;

public class ResignOperation implements Operation<ResignOperation.Request, Room> {

    public record Request(String code, String playerName) {}

    private final RoomStore store;

    public ResignOperation(RoomStore store) {
        this.store = store;
    }

    @Override
    public Room execute(Request request) {
        Room room = store.require(request.code());
        if (room.status() != GameStatus.IN_PROGRESS) throw new IllegalStateException("La partida no está en juego");
        Color color = room.colorOf(new Player(request.playerName()))
                .orElseThrow(() -> new IllegalStateException("No juegas en esta sala"));
        room.game().resign(color);
        store.save(room);
        return room;
    }
}