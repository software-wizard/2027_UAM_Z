package pl.uam.chess.gamepreparation;

import java.util.List;

public class SkillFactory {

    public Skill create(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Unknown skill");
        }
        return switch (name.trim()) {
            case "WHAT_CLICKED" -> new Skill(
                    "WHAT_CLICKED",
                    1,
                    1,
                    "Pokazuje kliknięte pole. Kosztuje 1 energii i zajmuje turę.");
            default -> throw new IllegalArgumentException("Unknown skill");
        };
    }

    public List<Skill> all() {
        return List.of(create("WHAT_CLICKED"));
    }
}
