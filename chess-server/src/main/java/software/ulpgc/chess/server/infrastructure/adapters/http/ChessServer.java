package software.ulpgc.chess.server.infrastructure.adapters.http;

import io.javalin.Javalin;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Handler;
import software.ulpgc.chess.server.architecture.domain.MoveValidator;
import software.ulpgc.chess.server.architecture.operations.*;
import software.ulpgc.chess.server.architecture.ports.RoomStore;
import software.ulpgc.chess.server.infrastructure.adapters.random.RandomCodeGenerator;
import software.ulpgc.chess.server.infrastructure.adapters.random.RandomColorAssigner;

public class ChessServer {
    private final RoomStore store;
    private final int maxActiveRooms;

    public ChessServer(RoomStore store, int maxActiveRooms) {
        this.store = store;
        this.maxActiveRooms = maxActiveRooms;
    }

    public Javalin start(int port) {
        return Javalin.create(this::configure).start(port);
    }

    private void configure(JavalinConfig config) {
        CreateRoomOperation createRoom = new CreateRoomOperation(store, new RandomCodeGenerator(), new RandomColorAssigner(), maxActiveRooms);
        config.routes.get("/rooms", sequential(new ListRoomsEndPoint(new ListRoomsOperation(store))));
        config.routes.post("/rooms", sequential(new CreateRoomEndPoint(createRoom)));
        config.routes.get("/rooms/{code}", sequential(new GetRoomEndPoint(new GetRoomOperation(store))));
        config.routes.post("/rooms/{code}/join", sequential(new JoinRoomEndPoint(new JoinRoomOperation(store))));
        config.routes.post("/rooms/{code}/moves", sequential(new MakeMoveEndPoint(new MakeMoveOperation(store, MoveValidator.standard()))));
        config.routes.post("/rooms/{code}/resign", sequential(new ResignEndPoint(new ResignOperation(store))));
        HttpErrors.register(config);
    }

    private Handler sequential(Handler handler) {
        return new SequentialHandler(handler);
    }
}