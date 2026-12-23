package software.ulpgc.chess.server.infrastructure.adapters.random;

import software.ulpgc.chess.server.architecture.ports.CodeGenerator;

import java.security.SecureRandom;

public class RandomCodeGenerator implements CodeGenerator {
    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 4;

    private final SecureRandom random = new SecureRandom();

    @Override
    public String next() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        return code.toString();
    }
}