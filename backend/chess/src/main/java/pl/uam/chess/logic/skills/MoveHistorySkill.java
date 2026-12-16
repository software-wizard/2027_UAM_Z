package pl.uam.chess.logic.skills;

import java.util.List;
import java.util.stream.Collectors;
import pl.uam.chess.model.Square;

public final class MoveHistorySkill extends GameSkill {

    public static final String NAME = "MOVE_HISTORY";
    public static final String DESCRIPTION = "Pokazuje ruchy, rzucone skille i kto je wykonał. Kosztuje 2 energii i zajmuje turę.";

    @Override
    public String name() {
        return NAME;
    }

    @Override
    public int energyCost() {
        return 2;
    }

    @Override
    public String description() {
        return DESCRIPTION;
    }

    @Override
    public String use(List<Square> tiles) {
        List<HistoryNote> history = session().history();
        if (history.isEmpty()) {
            throw new IllegalArgumentException("Nie ma jeszcze ruchu do pokazania");
        }
        return history.stream().map(HistoryNote::line).collect(Collectors.joining("\n"));
    }
}
