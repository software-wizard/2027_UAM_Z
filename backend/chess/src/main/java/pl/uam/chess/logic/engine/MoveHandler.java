package pl.uam.chess.logic.engine;

import pl.uam.chess.logic.move.MoveMaker;
import pl.uam.chess.logic.move.MoveRequested;
import pl.uam.chess.logic.pieces.ChessPosition;

final class MoveHandler {

    private final EventBus events;
    private final MoveMaker moveMaker;

    MoveHandler(Board board, ChessPosition position, EventBus events) {
        this.events = events;
        this.moveMaker = new MoveMaker(
                board::at,
                board::move,
                board::remove,
                board::put,
                board::replace,
                board::create,
                position);
    }

    void onRequested(MoveRequested event) {
        events.publish(moveMaker.play(event.getFrom(), event.getTo()));
    }
}
