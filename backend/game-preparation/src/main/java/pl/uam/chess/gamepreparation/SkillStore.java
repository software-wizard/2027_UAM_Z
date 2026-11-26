package pl.uam.chess.gamepreparation;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class SkillStore {

    private final SkillFactory factory = new SkillFactory();
    private final List<Skill> allSkills = List.copyOf(factory.all());

    List<Skill> getAllSkills() {
        return allSkills;
    }

    Skill create(String name) {
        return factory.create(name);
    }

    void buySkill(PrepPlayer aPlayer, Skill skill) {
        aPlayer.buy(skill);
    }
}
