package software.ulpgc.chess.server.infrastructure.adapters.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.server.architecture.model.GameStatus;
import software.ulpgc.chess.server.architecture.operations.ListRoomsOperation;

class ListRoomsEndPoint implements Handler {
    private final ListRoomsOperation operation;

    ListRoomsEndPoint(ListRoomsOperation operation) {
        this.operation = operation;
    }

    @Override
    public void handle(Context context) {
        String status = context.queryParam("status");
        GameStatus filter = status == null ? GameStatus.WAITING_FOR_OPPONENT : GameStatus.valueOf(status.toUpperCase());
        Json.write(context, 200, operation.execute(filter).stream().map(RoomView::new).toList());
    }
}