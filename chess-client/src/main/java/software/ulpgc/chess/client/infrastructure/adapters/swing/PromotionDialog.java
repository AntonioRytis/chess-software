package software.ulpgc.chess.client.infrastructure.adapters.swing;

import software.ulpgc.chess.client.architecture.model.Move;
import software.ulpgc.chess.client.architecture.model.RoomState;

import javax.swing.JOptionPane;

final class PromotionDialog {
    private static final String[] PIECES = {"QUEEN", "ROOK", "BISHOP", "KNIGHT"};
    private static final String[] NAMES = {"Dama", "Torre", "Alfil", "Caballo"};

    private PromotionDialog() {
    }

    static Move complete(Move move, RoomState room) {
        if (!isPromotion(move, room)) return move;
        int choice = JOptionPane.showOptionDialog(null, "¿En qué pieza se convierte el peón?", "Coronación",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, NAMES, NAMES[0]);
        return new Move(move.from(), move.to(), PIECES[Math.max(choice, 0)]);
    }

    private static boolean isPromotion(Move move, RoomState room) {
        boolean pawn = room.pieceAt(move.from()).filter(piece -> piece.endsWith("_PAWN")).isPresent();
        return pawn && (move.to().endsWith("8") || move.to().endsWith("1"));
    }
}