package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.RoomState;

import javax.swing.JButton;
import java.awt.Color;
import java.awt.Font;
import java.util.Optional;
import java.util.function.Consumer;

class SquareButton extends JButton {
    private static final Color LIGHT = new Color(201, 165, 120);
    private static final Color DARK = new Color(130, 92, 58);
    private static final Color SELECTED = new Color(214, 196, 60);
    private final String square;

    SquareButton(String square, Consumer<String> onClick) {
        this.square = square;
        setFont(new Font("Segoe UI Symbol", Font.PLAIN, 44));
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(true);
        addActionListener(e -> onClick.accept(square));
        highlight(false);
    }

    String square() {
        return square;
    }

    void showPiece(RoomState room) {
        Optional<String> piece = room.pieceAt(square);
        setText(piece.map(PieceSymbols::of).orElse(""));
        setForeground(piece.filter(name -> name.startsWith("WHITE")).isPresent() ? Color.WHITE : Color.BLACK);
    }

    void highlight(boolean selected) {
        setBackground(selected ? SELECTED : isDark() ? DARK : LIGHT);
    }

    private boolean isDark() {
        return (square.charAt(0) - 'a' + square.charAt(1) - '1') % 2 == 0;
    }
}