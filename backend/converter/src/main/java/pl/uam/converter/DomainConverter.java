package pl.uam.converter;

import pl.uam.chess.StartGameData;
import pl.uam.chess.gamepreparation.PlayerSide;
import pl.uam.chess.gamepreparation.PrepPlayer;
import pl.uam.chess.logic.PlayerInfo;
import pl.uam.chess.logic.skills.GameSkillFactory;
import pl.uam.chess.model.PieceColor;

public class DomainConverter {

    private final GameSkillFactory skills = new GameSkillFactory();

    public StartGameData toGame(PrepPlayer white, PrepPlayer black) {
        return new StartGameData(player(white), player(black));
    }

    private PlayerInfo player(PrepPlayer prepared) {
        return new PlayerInfo(
                color(prepared.getColor()).name(),
                prepared.getSkills().stream().map(skill -> skills.create(skill.getName())).toList(),
                PlayerInfo.STARTING_ENERGY);
    }

    private PieceColor color(PlayerSide side) {
        return switch (side) {
            case WHITE -> PieceColor.WHITE;
            case BLACK -> PieceColor.BLACK;
        };
    }
}
