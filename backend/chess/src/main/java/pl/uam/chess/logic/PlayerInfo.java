package pl.uam.chess.logic;

import java.util.List;
import java.util.Optional;
import lombok.Getter;
import pl.uam.chess.logic.skills.GameSkill;

@Getter
public class PlayerInfo {

    public static final int STARTING_ENERGY = 5;

    private final String name;
    private final List<GameSkill> skills;
    private int energy;

    public PlayerInfo(String name, List<GameSkill> skills) {
        this(name, skills, STARTING_ENERGY);
    }

    public PlayerInfo(String name, List<GameSkill> skills, int energy) {
        this.name = name;
        this.skills = skills == null ? List.of() : List.copyOf(skills);
        this.energy = energy;
    }

    public Optional<GameSkill> find(String skillName) {
        if (skillName == null) {
            return Optional.empty();
        }
        return skills.stream().filter(skill -> skillName.equals(skill.name())).findFirst();
    }

    public void spend(int cost) {
        if (cost < 0 || energy < cost) {
            throw new IllegalArgumentException("Za mało energii");
        }
        energy -= cost;
    }

    public void gain(int amount) {
        energy += amount;
    }
}
