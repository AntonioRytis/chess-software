package software.ulpgc.chess.server.infrastructure.adapters.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.server.architecture.operations.ColorChoice;
import software.ulpgc.chess.server.architecture.operations.CreateRoomOperation;

class CreateRoomEndPoint implements Handler {
    private final CreateRoomOperation operation;

    CreateRoomEndPoint(CreateRoomOperation operation) {
        this.operation = operation;
    }

    @Override
    public void handle(Context context) {
        CreateRoomBody body = Json.read(context, CreateRoomBody.class);
        ColorChoice color = body.color() == null ? null : ColorChoice.valueOf(body.color().toUpperCase());
        Json.write(context, 201, new RoomView(operation.execute(new CreateRoomOperation.Request(body.player(), color))));
    }

    record CreateRoomBody(String player, String color) {}
}