package software.ulpgc.chess.client.infrastructure.adapters.http;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import software.ulpgc.chess.client.architecture.ports.ChessServiceException;

import static software.ulpgc.chess.client.architecture.ports.ChessServiceException.Reason.INVALID_RESPONSE;

class ResponseReader {
    private static final Gson GSON = new Gson();

    static <T> T read(String json, Class<T> type) {
        try {
            T value = GSON.fromJson(json, type);
            if (value != null) return value;
        } catch (JsonParseException e) {
            throw invalid();
        }
        throw invalid();
    }

    private static ChessServiceException invalid() {
        return new ChessServiceException(INVALID_RESPONSE, "La respuesta del servidor no tiene el formato esperado");
    }
}