package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.RoomListener;
import software.ulpgc.chess.client.architecture.model.RoomState;

import javax.swing.JFrame;

public class WindowTitle implements RoomListener {
    private final JFrame window;
    private final GameController controller;

    public WindowTitle(JFrame window, GameController controller) {
        this.window = window;
        this.controller = controller;
    }

    @Override
    public void roomChanged(RoomState room) {
        controller.seat().ifPresent(seat -> window.setTitle("Ajedrez · " + seat.player() + " con " + colorName(room, seat.player())));
    }

    private static String colorName(RoomState room, String player) {
        return room.colorOf(player).map(color -> color.equals("WHITE") ? "blancas" : "negras").orElse("?");
    }
}