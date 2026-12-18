package software.ulpgc.chess.server.architecture.model.board;

public record Square(int column, int row) {

    public Square {
        if (column < 0 || column > 7 || row < 0 || row > 7)
            throw new IllegalArgumentException("Casilla fuera del tablero");
    }

    public static Square of(String name) {
        if (name == null || name.length() != 2)
            throw new IllegalArgumentException("Casilla no válida: " + name);
        return new Square(name.charAt(0) - 'a', name.charAt(1) - '1');
    }

    public String name() {
        return "" + (char) ('a' + column) + (row + 1);
    }

    public boolean isLastRow() {
        return row == 0 || row == 7;
    }
}