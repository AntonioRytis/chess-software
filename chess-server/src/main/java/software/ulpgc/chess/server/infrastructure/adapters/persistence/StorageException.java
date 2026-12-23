package software.ulpgc.chess.server.infrastructure.adapters.persistence;

public class StorageException extends RuntimeException {

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}