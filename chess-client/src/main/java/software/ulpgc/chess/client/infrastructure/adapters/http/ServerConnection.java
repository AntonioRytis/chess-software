package software.ulpgc.chess.client.infrastructure.adapters.http;

import software.ulpgc.chess.client.architecture.ports.ChessServiceException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.time.Duration;

import static software.ulpgc.chess.client.architecture.ports.ChessServiceException.Reason.*;

public class ServerConnection {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
    private final URI baseUri;

    public ServerConnection(URI baseUri) {
        this.baseUri = baseUri;
    }

    public String get(String path) {
        return send(request(path).GET().build());
    }

    public String post(String path, String json) {
        return send(request(path)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build());
    }

    private HttpRequest.Builder request(String path) {
        return HttpRequest.newBuilder(baseUri.resolve(path)).timeout(TIMEOUT);
    }

    private String send(HttpRequest request) {
        try {
            return bodyOf(client.send(request, HttpResponse.BodyHandlers.ofString()));
        } catch (HttpTimeoutException e) {
            throw new ChessServiceException(UNREACHABLE, "Tiempo de espera agotado");
        } catch (IOException e) {
            throw new ChessServiceException(UNREACHABLE, "No hay conexión con " + baseUri);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ChessServiceException(UNREACHABLE, "La petición se interrumpió");
        }
    }

    private String bodyOf(HttpResponse<String> response) {
        if (response.statusCode() / 100 == 2) return response.body();
        throw new ChessServiceException(REJECTED, ErrorBody.messageOf(response));
    }
}