package pl.uam.chess.logic.skills;

import lombok.AllArgsConstructor;
import pl.uam.chess.model.Piece;
import pl.uam.chess.model.Square;

import java.util.Optional;

@AllArgsConstructor
public class FreezeSkill {

    private final ClickSkillDispatcher dispacher;

    void use(Square aSquare) {
        Optional<Piece> pieceFromDispatcher = dispacher.findPiecesFromSingleSelection(aSquare);


//        freeze
    }
}
