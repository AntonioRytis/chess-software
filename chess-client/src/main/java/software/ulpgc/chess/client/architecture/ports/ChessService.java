package software.ulpgc.chess.client.architecture.ports;

import software.ulpgc.chess.client.architecture.model.Move;
import software.ulpgc.chess.client.architecture.model.RoomState;
import software.ulpgc.chess.client.architecture.model.Seat;

import java.util.List;

public interface ChessService {

    List<RoomState> waitingRooms();

    RoomState create(String player, String color);

    RoomState room(String code);

    RoomState join(Seat seat);

    RoomState move(Seat seat, Move move);

    RoomState resign(Seat seat);
}