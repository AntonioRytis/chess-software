package software.ulpgc.chess.server.architecture.model;

import software.ulpgc.chess.server.architecture.model.board.PieceType;

public enum Promotion {
    QUEEN(PieceType.QUEEN), ROOK(PieceType.ROOK), BISHOP(PieceType.BISHOP), KNIGHT(PieceType.KNIGHT);

    private final PieceType pieceType;

    Promotion(PieceType pieceType) {
        this.pieceType = pieceType;
    }

    public PieceType pieceType() {
        return pieceType;
    }
}