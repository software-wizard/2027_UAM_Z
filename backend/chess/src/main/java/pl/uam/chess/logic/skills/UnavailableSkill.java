package pl.uam.chess.logic.skills;

import java.util.List;
import pl.uam.chess.model.Square;

public final class UnavailableSkill extends GameSkill {

    static final String NOT_READY = "Ten skill nie jest jeszcze dostępny w partii";

    private final String name;

    public UnavailableSkill(String name) {
        this.name = name;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public int energyCost() {
        return 1;
    }

    @Override
    public String description() {
        return NOT_READY;
    }

    @Override
    public String use(List<Square> tiles) {
        throw new IllegalArgumentException(NOT_READY);
    }
}
