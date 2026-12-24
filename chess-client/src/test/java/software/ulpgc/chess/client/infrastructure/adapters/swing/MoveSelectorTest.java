package software.ulpgc.chess.client.infrastructure.adapters.swing;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.client.architecture.model.Move;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class MoveSelectorTest {

    @Test
    void first_click_only_selects_the_origin() {
        MoveSelector selector = new MoveSelector();
        assertTrue(selector.click("e2").isEmpty());
        assertEquals(Optional.of("e2"), selector.selected());
    }

    @Test
    void second_click_builds_the_move_and_forgets_the_origin() {
        MoveSelector selector = new MoveSelector();
        selector.click("e2");
        assertEquals(Optional.of(Move.of("e2", "e4")), selector.click("e4"));
        assertTrue(selector.selected().isEmpty());
    }

    @Test
    void clicking_the_same_square_twice_cancels_the_selection() {
        MoveSelector selector = new MoveSelector();
        selector.click("d2");
        assertTrue(selector.click("d2").isEmpty());
        assertTrue(selector.selected().isEmpty());
    }
}