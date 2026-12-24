package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.RoomListener;
import software.ulpgc.chess.client.architecture.model.RoomState;

import javax.swing.JPanel;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class BoardPanel extends JPanel implements RoomListener {
    private final List<SquareButton> buttons = new ArrayList<>();
    private String orientation = "WHITE";

    public BoardPanel(Consumer<String> onClick) {
        super(new GridLayout(8, 8));
        for (int row = 8; row >= 1; row--)
            for (char column = 'a'; column <= 'h'; column++)
                add(buttonFor("" + column + row, onClick));
    }

    @Override
    public void roomChanged(RoomState room) {
        buttons.forEach(button -> button.showPiece(room));
    }

    public void highlight(String selected) {
        buttons.forEach(button -> button.highlight(button.square().equals(selected)));
    }

    public void orientFor(String color) {
        if (color.equals(orientation)) return;
        orientation = color;
        removeAll();
        List<SquareButton> order = color.equals("BLACK") ? buttons.reversed() : buttons;
        order.forEach(this::add);
        revalidate();
        repaint();
    }

    private SquareButton buttonFor(String square, Consumer<String> onClick) {
        SquareButton button = new SquareButton(square, onClick);
        buttons.add(button);
        return button;
    }
}