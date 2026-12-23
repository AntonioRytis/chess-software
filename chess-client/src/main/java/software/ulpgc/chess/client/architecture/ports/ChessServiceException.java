package software.ulpgc.chess.client.architecture.ports;

public class ChessServiceException extends RuntimeException {
    private final Reason reason;

    public ChessServiceException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }

    public enum Reason {
        REJECTED("El servidor rechazó la petición"),
        UNREACHABLE("No se pudo conectar con el servidor"),
        INVALID_RESPONSE("El servidor devolvió una respuesta no válida");

        private final String title;

        Reason(String title) {
            this.title = title;
        }

        public String title() {
            return title;
        }
    }
}