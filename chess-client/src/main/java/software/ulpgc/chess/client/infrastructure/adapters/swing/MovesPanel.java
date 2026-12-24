package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.RoomListener;
import software.ulpgc.chess.client.architecture.model.RoomState;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.JScrollPane;
import java.awt.Dimension;
import java.util.List;

public class MovesPanel extends JScrollPane implements RoomListener {
    private final DefaultListModel<String> lines = new DefaultListModel<>();

    public MovesPanel() {
        setViewportView(new JList<>(lines));
        setPreferredSize(new Dimension(160, 0));
    }

    @Override
    public void roomChanged(RoomState room) {
        List<String> moves = room.moves();
        lines.clear();
        for (int i = 0; i < moves.size(); i++)
            lines.addElement(lineOf(i, moves.get(i)));
    }

    private static String lineOf(int index, String move) {
        String[] parts = move.split("-");
        String number = (index / 2 + 1) + (index % 2 == 0 ? ". " : "... ");
        return number + parts[0] + " → " + parts[1];
    }
}