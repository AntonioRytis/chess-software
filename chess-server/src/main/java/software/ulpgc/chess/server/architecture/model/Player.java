package software.ulpgc.chess.server.architecture.model;

public record Player(String name) {

    public Player {
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacío");
        name = name.trim();
    }
}