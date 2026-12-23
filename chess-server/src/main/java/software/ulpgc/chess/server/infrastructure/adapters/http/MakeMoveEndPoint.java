package software.ulpgc.chess.server.infrastructure.adapters.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;
import software.ulpgc.chess.server.architecture.model.Move;
import software.ulpgc.chess.server.architecture.model.Promotion;
import software.ulpgc.chess.server.architecture.model.board.Square;
import software.ulpgc.chess.server.architecture.operations.MakeMoveOperation;

class MakeMoveEndPoint implements Handler {
    private final MakeMoveOperation operation;

    MakeMoveEndPoint(MakeMoveOperation operation) {
        this.operation = operation;
    }

    @Override
    public void handle(Context context) {
        MoveBody body = Json.read(context, MoveBody.class);
        Move move = new Move(Square.of(body.from()), Square.of(body.to()), promotionOf(body));
        Json.write(context, 200, new RoomView(operation.execute(new MakeMoveOperation.Request(context.pathParam("code"), body.player(), move))));
    }

    private Promotion promotionOf(MoveBody body) {
        return body.promotion() == null ? null : Promotion.valueOf(body.promotion().toUpperCase());
    }

    record MoveBody(String player, String from, String to, String promotion) {}
}