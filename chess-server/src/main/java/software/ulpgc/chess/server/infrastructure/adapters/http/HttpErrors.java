package software.ulpgc.chess.server.infrastructure.adapters.http;

import com.google.gson.JsonParseException;
import io.javalin.config.JavalinConfig;
import io.javalin.http.Context;

import java.util.Map;
import java.util.NoSuchElementException;

class HttpErrors {

    private HttpErrors() {}

    static void register(JavalinConfig config) {
        config.routes.exception(IllegalArgumentException.class, (e, context) -> reply(context, 400, e.getMessage()));
        config.routes.exception(JsonParseException.class, (e, context) -> reply(context, 400, "El JSON de la petición no es válido"));
        config.routes.exception(NoSuchElementException.class, (e, context) -> reply(context, 404, e.getMessage()));
        config.routes.exception(IllegalStateException.class, (e, context) -> reply(context, 409, e.getMessage()));
        config.routes.exception(Exception.class, (e, context) -> reply(context, 500, "Error interno del servidor"));
    }

    private static void reply(Context context, int status, String message) {
        Json.write(context, status, Map.of("error", message == null ? "Error" : message));
    }
}