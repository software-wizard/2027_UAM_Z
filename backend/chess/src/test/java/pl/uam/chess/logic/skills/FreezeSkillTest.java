package pl.uam.chess.logic.skills;

import org.junit.jupiter.api.Test;
import pl.uam.chess.logic.move.Board;
import pl.uam.chess.model.*;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class FreezeSkillTest {


    public static final Square SQUARE = new Square(Column.C, Row.R1);
    public static final Square EPMTY_SQUARE = new Square(Column.C, Row.R2);

    @Test
    void x(){
        King piece = new King(PieceColor.WHITE);
        Board board = new Board();
        board.put(piece, SQUARE);

        SkillFactory factory = new SkillFactory(board);
        FreezeSkill skill = factory.create("FREEZE");
        skill.use(SQUARE);

//        assercja
    }
}