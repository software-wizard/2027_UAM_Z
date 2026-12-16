package pl.uam.chess.logic.skills;

import java.util.List;
import pl.uam.chess.model.Square;

public final class WhatClickedSkill extends GameSkill {

    public static final String NAME = "WHAT_CLICKED";
    public static final String DESCRIPTION = "Pokazuje kliknięte pole. Kosztuje 1 energii i zajmuje turę.";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public int energyCost() {
        return 1;
    }

    @Override
    public String description() {
        return DESCRIPTION;
    }

    @Override
    public boolean targetsSquare() {
        return true;
    }

    @Override
    public String use(List<Square> tiles) {
        if (tiles.size() != 1 || tiles.get(0) == null) {
            throw new IllegalArgumentException("Wskaż jedno pole");
        }
        Square square = tiles.get(0);
        session().mark(square);
        return "Kliknięto " + square.notation();
    }
}
