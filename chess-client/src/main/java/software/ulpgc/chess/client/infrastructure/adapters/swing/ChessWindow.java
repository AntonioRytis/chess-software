package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.CurrentRoom;
import software.ulpgc.chess.client.architecture.ports.ChessService;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;

public class ChessWindow extends JFrame {
    private static final int REFRESH_MILLIS = 2000;
    private final CurrentRoom current = new CurrentRoom();
    private final BoardPanel board = new BoardPanel(this::squareClicked);
    private final GameController game;
    private final MoveController moveController;

    public ChessWindow(ChessService service) {
        super("Ajedrez · chess-software");
        this.game = new GameController(service, current);
        this.moveController = new MoveController(service, current, game);
        StatusLabel status = new StatusLabel();
        MovesPanel moves = new MovesPanel();
        current.addListener(room -> board.orientFor(game.seat()
                .flatMap(seat -> room.colorOf(seat.player())).orElse("WHITE")));
        current.addListener(board);
        current.addListener(status);
        current.addListener(moves);
        current.addListener(new WindowTitle(this, game));
        current.addListener(room -> board.highlight(moveController.selected()));
        placeComponents(new RoomActions(game), status, moves);
        new Timer(REFRESH_MILLIS, e -> game.refresh()).start();
    }

    private void placeComponents(RoomActions actions, StatusLabel status, MovesPanel moves) {
        JPanel top = new JPanel(new BorderLayout());
        top.add(actions, BorderLayout.NORTH);
        top.add(status, BorderLayout.SOUTH);
        add(top, BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(moves, BorderLayout.EAST);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 700);
        setLocationRelativeTo(null);
    }

    private void squareClicked(String square) {
        moveController.click(square);
        board.highlight(moveController.selected());
    }
}