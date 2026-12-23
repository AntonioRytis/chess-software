package software.ulpgc.chess.client.architecture.model;

public record Move(String from, String to, String promotion) {

    public static Move of(String from, String to) {
        return new Move(from, to, "QUEEN");
    }
}