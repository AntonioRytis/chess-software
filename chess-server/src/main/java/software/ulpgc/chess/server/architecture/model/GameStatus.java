package software.ulpgc.chess.server.architecture.model;

public enum GameStatus {
    WAITING_FOR_OPPONENT, IN_PROGRESS, FINISHED;

    public boolean isActive() {
        return this != FINISHED;
    }
}