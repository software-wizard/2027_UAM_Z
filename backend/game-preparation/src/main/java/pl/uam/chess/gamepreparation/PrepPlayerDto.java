package pl.uam.chess.gamepreparation;

import java.util.List;
import lombok.Value;

@Value
public class PrepPlayerDto {
    PlayerSide color;
    int coins;
    List<Skill> skills;
}
