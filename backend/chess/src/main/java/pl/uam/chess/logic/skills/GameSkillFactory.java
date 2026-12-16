package pl.uam.chess.logic.skills;

public class GameSkillFactory {

    public GameSkill create(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Nieznany skill");
        }
        return switch (name) {
            case MoveHistorySkill.NAME -> new MoveHistorySkill();
            case WhatClickedSkill.NAME -> new WhatClickedSkill();
            default -> new UnavailableSkill(name);
        };
    }
}
