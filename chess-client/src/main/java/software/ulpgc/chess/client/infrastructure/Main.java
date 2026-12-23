package software.ulpgc.chess.client.infrastructure;

import software.ulpgc.chess.client.architecture.model.Move;
import software.ulpgc.chess.client.architecture.model.RoomState;
import software.ulpgc.chess.client.architecture.model.Seat;
import software.ulpgc.chess.client.architecture.ports.ChessService;
import software.ulpgc.chess.client.architecture.ports.ChessServiceException;
import software.ulpgc.chess.client.infrastructure.adapters.http.HttpChessService;
import software.ulpgc.chess.client.infrastructure.adapters.http.ServerConnection;

import java.net.URI;

public class Main {
    public static void main(String[] args) {
        ChessService service = new HttpChessService(new ServerConnection(URI.create("http://localhost:7070")));
        RoomState created = service.create("Marta", "WHITE");
        System.out.println("Sala creada: " + created.code());
        Seat marta = new Seat(created.code(), "Marta");
        service.join(new Seat(created.code(), "Pedro"));
        RoomState after = service.move(marta, Move.of("e2", "e4"));
        System.out.println("En e4 hay: " + after.pieceAt("e4").orElse("nada"));
        System.out.println("Turno de: " + after.turn());
        try {
            service.move(marta, Move.of("d2", "d4"));
        } catch (ChessServiceException e) {
            System.out.println(e.reason().title() + ": " + e.getMessage());
        }
    }
}