package pl.uam.chess.gamepreparation;

import java.util.Arrays;
import java.util.List;

public class SkillFactory {

    private enum SkillName {
        A,
        B,
        C
    }

    public Skill create(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Unknown skill");
        }
        try {
            return create(SkillName.valueOf(name.trim()));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Unknown skill");
        }
    }

    public List<Skill> all() {
        return Arrays.stream(SkillName.values()).map(this::create).toList();
    }

    private Skill create(SkillName name) {
        int cost = switch (name) {
            case A -> 1;
            case B -> 5;
            case C -> 9;
        };
        return new Skill(name.name(), cost, "To jest skill " + name.name() + ", tu powinien być opis");
    }
}
