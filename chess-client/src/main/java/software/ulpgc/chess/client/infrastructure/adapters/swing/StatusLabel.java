package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.RoomListener;
import software.ulpgc.chess.client.architecture.model.RoomState;

import javax.swing.JLabel;

public class StatusLabel extends JLabel implements RoomListener {

    public StatusLabel() {
        super("Crea una sala o únete con un código", CENTER);
    }

    @Override
    public void roomChanged(RoomState room) {
        setText("Sala " + room.code() + " · " + describe(room));
    }

    private static String describe(RoomState room) {
        if (room.isWaitingForOpponent()) return "Esperando rival...";
        if (room.isFinished()) return "Ganan las " + colorName(room.winner());
        return "Turno de las " + colorName(room.turn());
    }

    private static String colorName(String color) {
        return "WHITE".equals(color) ? "blancas" : "negras";
    }
}