package software.ulpgc.chess.server.infrastructure.adapters.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.server.architecture.operations.GetRoomOperation;

class GetRoomEndPoint implements Handler {
    private final GetRoomOperation operation;

    GetRoomEndPoint(GetRoomOperation operation) {
        this.operation = operation;
    }

    @Override
    public void handle(Context context) {
        Json.write(context, 200, new RoomView(operation.execute(context.pathParam("code"))));
    }
}