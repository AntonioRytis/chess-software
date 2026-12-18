package software.ulpgc.chess.server.architecture.operations;

public interface Operation<I, O> {
    O execute(I input);
}