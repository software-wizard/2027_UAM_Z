package pl.uam.chess.logic.skills;

import pl.uam.chess.logic.move.Board;
import pl.uam.chess.model.Piece;
import pl.uam.chess.model.Square;

import java.util.List;
import java.util.Optional;

public class ClickSkillDispatcher {

    private final Board board;

    public ClickSkillDispatcher(Board aBoard) {
        board = aBoard;
    }

    List<Piece> findPiecesFromSelection(Square square){

//        tu wrócimy

        return List.of(board.at(square));
    }

    Optional<Piece> findPiecesFromSingleSelection(Square square){
        return Optional.ofNullable(board.at(square));
    }
}
