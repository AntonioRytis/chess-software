package software.ulpgc.chess.server.infrastructure.adapters.http;

import io.javalin.http.Context;
import io.javalin.http.Handler;

class SequentialHandler implements Handler {
    private static final Object LOCK = new Object();

    private final Handler handler;

    SequentialHandler(Handler handler) {
        this.handler = handler;
    }

    @Override
    public void handle(Context context) throws Exception {
        synchronized (LOCK) {
            handler.handle(context);
        }
    }
}