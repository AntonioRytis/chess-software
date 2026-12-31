package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.Seat;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;

public class RoomActions extends JPanel {
    private static final String[] COLORS = {"RANDOM", "WHITE", "BLACK"};
    private final JTextField playerField = new JTextField(8);
    private final JComboBox<String> colorBox = new JComboBox<>(new String[]{"Al azar", "Blancas", "Negras"});
    private final JTextField codeField = new JTextField(5);

    public RoomActions(GameController controller) {
        super(new FlowLayout(FlowLayout.LEFT));
        add(new JLabel("Nombre:"));
        add(playerField);
        add(colorBox);
        add(button("Crear sala", () -> controller.create(player(), COLORS[colorBox.getSelectedIndex()])));
        add(new JLabel("Código:"));
        add(codeField);
        add(button("Unirse", () -> controller.join(new Seat(code(), player()))));
        add(button("Ver", () -> controller.watch(code())));
        add(button("Rendirse", controller::resign));
    }

    private String player() {
        return playerField.getText().trim();
    }

    private String code() {
        return codeField.getText().trim().toUpperCase();
    }

    private static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }
}