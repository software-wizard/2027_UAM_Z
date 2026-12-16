package pl.uam.chess.logic.engine;

import java.util.List;
import pl.uam.chess.logic.PlayerInfo;
import pl.uam.chess.logic.skills.GameSkill;
import pl.uam.chess.model.PieceColor;
import pl.uam.chess.model.Square;

final class SkillCaster {

    void cast(GameSession session, String skillName, Square target) {
        if (session.mate()) {
            throw new IllegalArgumentException("Partia jest skończona");
        }
        if (skillName == null || skillName.isBlank()) {
            throw new IllegalArgumentException("Nieznany skill");
        }
        PlayerInfo actor = session.playerToMove();
        GameSkill skill = actor.find(skillName)
                .orElseThrow(() -> new IllegalArgumentException("Nie masz tego skillu"));
        if (actor.getEnergy() < skill.energyCost()) {
            throw new IllegalArgumentException("Za mało energii");
        }
        if (skill.targetsSquare() && target == null) {
            throw new IllegalArgumentException("Wskaż jedno pole");
        }
        List<Square> tiles = target == null ? List.of() : List.of(target);
        PieceColor side = session.turn();
        String message = skill.use(tiles);
        if (!skill.targetsSquare()) {
            session.clearMark();
        }
        actor.spend(skill.energyCost());
        session.recordSkill(side, skill.name(), target);
        session.showFeedback(message);
        session.passTurn();
    }
}
