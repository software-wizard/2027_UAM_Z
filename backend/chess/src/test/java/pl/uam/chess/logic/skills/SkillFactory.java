package pl.uam.chess.logic.skills;

import pl.uam.chess.logic.move.Board;

import java.util.List;

public class SkillFactory {

    private final Board board;

    public SkillFactory(Board aBoard) {
        board = aBoard;
    }

    FreezeSkill create(String aFREEZE) {
        return new FreezeSkill(new ClickSkillDispatcher(board));
    }
}
