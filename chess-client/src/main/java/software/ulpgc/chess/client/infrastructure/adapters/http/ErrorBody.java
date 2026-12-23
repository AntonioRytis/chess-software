package software.ulpgc.chess.client.infrastructure.adapters.http;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.net.http.HttpResponse;

record ErrorBody(String error) {
    private static final Gson GSON = new Gson();

    static String messageOf(HttpResponse<String> response) {
        try {
            ErrorBody body = GSON.fromJson(response.body(), ErrorBody.class);
            if (body != null && body.error() != null) return body.error();
        } catch (JsonParseException ignored) {
        }
        return "Error HTTP " + response.statusCode();
    }
}