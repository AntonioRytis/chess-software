package software.ulpgc.chess.server.architecture.model;

import software.ulpgc.chess.server.architecture.model.board.Color;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public class Room {
    private final String code;
    private final Game game = new Game();
    private final Map<Color, Player> players = new EnumMap<>(Color.class);

    public Room(String code, Player creator, Color creatorColor) {
        this.code = code;
        players.put(creatorColor, creator);
    }

    public String code() { return code; }

    public Game game() { return game; }

    public Optional<Player> player(Color color) { return Optional.ofNullable(players.get(color)); }

    public GameStatus status() {
        if (players.size() < 2) return GameStatus.WAITING_FOR_OPPONENT;
        return game.isOver() ? GameStatus.FINISHED : GameStatus.IN_PROGRESS;
    }

    public void join(Player player) {
        if (players.size() == 2) throw new IllegalStateException("La sala está completa");
        if (players.containsValue(player)) throw new IllegalStateException("Ya estás en esta sala");
        Color free = players.containsKey(Color.WHITE) ? Color.BLACK : Color.WHITE;
        players.put(free, player);
    }

    public Optional<Color> colorOf(Player player) {
        return players.entrySet().stream()
                .filter(entry -> entry.getValue().equals(player))
                .map(Map.Entry::getKey)
                .findFirst();
    }
}