package software.ulpgc.chess.server.architecture.operations;

import software.ulpgc.chess.server.architecture.model.Player;
import software.ulpgc.chess.server.architecture.model.Room;
import software.ulpgc.chess.server.architecture.ports.CodeGenerator;
import software.ulpgc.chess.server.architecture.ports.ColorAssigner;
import software.ulpgc.chess.server.architecture.ports.RoomStore;

public class CreateRoomOperation implements Operation<CreateRoomOperation.Request, Room> {

    public record Request(String playerName, ColorChoice color) {
        public Request {
            if (color == null) color = ColorChoice.RANDOM;
        }
    }

    private final RoomStore store;
    private final CodeGenerator codes;
    private final ColorAssigner colors;
    private final int maxActiveRooms;

    public CreateRoomOperation(RoomStore store, CodeGenerator codes, ColorAssigner colors, int maxActiveRooms) {
        this.store = store;
        this.codes = codes;
        this.colors = colors;
        this.maxActiveRooms = maxActiveRooms;
    }

    @Override
    public Room execute(Request request) {
        if (activeRooms() >= maxActiveRooms) throw new IllegalStateException("Se ha alcanzado el máximo de salas activas");
        Room room = new Room(newCode(), new Player(request.playerName()), request.color().resolve(colors));
        store.save(room);
        return room;
    }

    private String newCode() {
        String code = codes.next();
        while (store.find(code).isPresent()) code = codes.next();
        return code;
    }

    private long activeRooms() {
        return store.all().stream().filter(room -> room.status().isActive()).count();
    }
}