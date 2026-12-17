package software.ulpgc.chess.server.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameStatusTest {

    @Test
    void waitingAndInProgressAreActive() {
        assertTrue(GameStatus.WAITING_FOR_OPPONENT.isActive());
        assertTrue(GameStatus.IN_PROGRESS.isActive());
    }

    @Test
    void finishedIsNotActive() {
        assertFalse(GameStatus.FINISHED.isActive());
    }
}