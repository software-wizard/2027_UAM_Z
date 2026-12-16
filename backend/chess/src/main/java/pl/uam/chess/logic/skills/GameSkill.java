package pl.uam.chess.logic.skills;

import java.util.List;
import pl.uam.chess.logic.engine.GameSession;
import pl.uam.chess.model.Square;

public abstract class GameSkill {

    private GameSession session;

    public final void bind(GameSession session) {
        this.session = session;
    }

    protected final GameSession session() {
        return session;
    }

    public abstract String name();

    public abstract int energyCost();

    public abstract String description();

    public boolean targetsSquare() {
        return false;
    }

    public abstract String use(List<Square> tiles);
}
