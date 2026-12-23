package software.ulpgc.chess.server.infrastructure.adapters.random;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.server.architecture.model.board.Color;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RandomAdaptersTest {

    @Test
    void codesHaveFourCharactersWithoutConfusingOnes() {
        String code = new RandomCodeGenerator().next();

        assertTrue(code.matches("[A-HJ-NP-Z2-9]{4}"));
    }

    @Test
    void codesAreDifferentEachTime() {
        RandomCodeGenerator generator = new RandomCodeGenerator();
        Set<String> codes = new HashSet<>();

        for (int i = 0; i < 100; i++) codes.add(generator.next());

        assertTrue(codes.size() > 90);
    }

    @Test
    void colorDrawGivesBothColors() {
        RandomColorAssigner assigner = new RandomColorAssigner();
        Set<Color> colors = new HashSet<>();

        for (int i = 0; i < 100; i++) colors.add(assigner.assign());

        assertEquals(Set.of(Color.WHITE, Color.BLACK), colors);
    }
}