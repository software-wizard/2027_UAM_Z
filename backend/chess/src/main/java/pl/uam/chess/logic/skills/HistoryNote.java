package pl.uam.chess.logic.skills;

import pl.uam.chess.logic.move.MovePlayed;
import pl.uam.chess.model.PieceColor;
import pl.uam.chess.model.Square;

public final class HistoryNote {

    private final String line;

    public HistoryNote(MovePlayed move) {
        this.line = MoveDescription.of(move);
    }

    public HistoryNote(PieceColor side, String skillName, Square target) {
        String action = target == null ? skillName : skillName + " " + target.notation();
        this.line = side.name() + " " + action;
    }

    public String line() {
        return line;
    }
}
