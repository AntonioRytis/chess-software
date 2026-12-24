package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.ports.ChessServiceException;

import javax.swing.JOptionPane;

final class ErrorDialog {

    private ErrorDialog() {
    }

    static void show(ChessServiceException error) {
        JOptionPane.showMessageDialog(null, error.getMessage(), error.reason().title(), JOptionPane.ERROR_MESSAGE);
    }
}