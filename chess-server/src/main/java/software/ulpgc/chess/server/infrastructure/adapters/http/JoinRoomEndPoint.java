package software.ulpgc.chess.server.infrastructure.adapters.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.server.architecture.operations.JoinRoomOperation;

class JoinRoomEndPoint implements Handler {
    private final JoinRoomOperation operation;

    JoinRoomEndPoint(JoinRoomOperation operation) {
        this.operation = operation;
    }

    @Override
    public void handle(Context context) {
        PlayerBody body = Json.read(context, PlayerBody.class);
        Json.write(context, 200, new RoomView(operation.execute(new JoinRoomOperation.Request(context.pathParam("code"), body.player()))));
    }
}