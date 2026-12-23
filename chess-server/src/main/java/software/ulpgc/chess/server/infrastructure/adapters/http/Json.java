package software.ulpgc.chess.server.infrastructure.adapters.http;

import com.google.gson.Gson;
import io.javalin.http.Context;

class Json {
    private static final Gson GSON = new Gson();

    private Json() {}

    static <T> T read(Context context, Class<T> type) {
        T body = GSON.fromJson(context.body(), type);
        if (body == null) throw new IllegalArgumentException("Falta el cuerpo JSON de la petición");
        return body;
    }

    static void write(Context context, int status, Object value) {
        context.status(status).contentType("application/json").result(GSON.toJson(value));
    }
}