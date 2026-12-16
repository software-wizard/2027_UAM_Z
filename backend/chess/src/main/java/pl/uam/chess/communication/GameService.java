package pl.uam.chess.communication;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.uam.chess.StartGameData;
import pl.uam.chess.logic.PlayerInfo;
import pl.uam.chess.logic.engine.GameSession;
import pl.uam.chess.logic.skills.GameSkill;
import pl.uam.chess.model.Column;
import pl.uam.chess.model.LegalMove;
import pl.uam.chess.model.Piece;
import pl.uam.chess.model.Row;
import pl.uam.chess.model.Square;

@Service
public class GameService {

    private GameSession session;

    public synchronized GameView view() {
        return prepareGameView();
    }

    public synchronized GameView start(StartGameData aGameData) {
        if (aGameData == null) {
            aGameData = new StartGameData(
                    new PlayerInfo("WHITE", List.of()),
                    new PlayerInfo("BLACK", List.of()));
        }
        session = new GameSession(aGameData);
        return prepareGameView();
    }

    public synchronized GameView click(Column column, Row row) {
        session.click(column, row);
        return prepareGameView();
    }

    public synchronized GameView useSkill(String skill, Column column, Row row) {
        try {
            Square target = column == null || row == null ? null : Square.at(column, row);
            session.useSkill(skill, target);
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        return prepareGameView();
    }

    private GameView prepareGameView() {
        Map<String, PieceView> cells = new LinkedHashMap<>();
        for (Square square : Square.all()) {
            Piece piece = session.pieceAt(square);
            if (piece != null) {
                cells.put(square.notation(), new PieceView(piece.name(), piece.color().name()));
            }
        }
        Square selected = session.selected();
        Square marked = session.marked();
        List<MoveView> legalMoves = new ArrayList<>();
        for (LegalMove move : session.legalMoves()) {
            legalMoves.add(new MoveView(move.getColumn(), move.getRow(), move.isCapture()));
        }
        return new GameView(
                cells,
                session.turn().name(),
                selected == null ? null : new SquareView(selected.getColumn(), selected.getRow()),
                legalMoves,
                playerView(session.getWhite()),
                playerView(session.getBlack()),
                session.feedback(),
                session.mate(),
                marked == null ? null : new SquareView(marked.getColumn(), marked.getRow()));
    }

    private PlayerView playerView(PlayerInfo player) {
        List<SkillView> skills = player.getSkills().stream()
                .map(this::skillView)
                .toList();
        return new PlayerView(player.getEnergy(), skills);
    }

    private SkillView skillView(GameSkill skill) {
        return new SkillView(skill.name(), skill.energyCost(), skill.description(), skill.targetsSquare());
    }
}
