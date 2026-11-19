package pl.uam.chess.gamepreparation;

import java.util.ArrayList;
import java.util.List;

public class SkillStore {

    private final List<Skill> allSkills = new ArrayList<>();
    private final List<Skill> availableSkills= new ArrayList<>();


    void buySkill(PrepPlayer aPlayer, Skill skill) {
        aPlayer.buy(skill);
    }
}
