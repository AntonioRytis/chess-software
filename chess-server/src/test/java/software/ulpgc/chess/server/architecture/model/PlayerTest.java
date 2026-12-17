package software.ulpgc.chess.server.architecture.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PlayerTest {

    @Test
    void removesSpacesAroundTheName() {
        assertEquals("Ana", new Player("  Ana  ").name());
    }

    @Test
    void rejectsEmptyNames() {
        assertThrows(IllegalArgumentException.class, () -> new Player(""));
        assertThrows(IllegalArgumentException.class, () -> new Player("   "));
        assertThrows(IllegalArgumentException.class, () -> new Player(null));
    }
}