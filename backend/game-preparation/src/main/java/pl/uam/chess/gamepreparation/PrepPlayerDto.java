package pl.uam.chess.gamepreparation;

import java.util.List;
import lombok.Value;
import pl.uam.chess.model.PieceColor;

@Value
public class PrepPlayerDto {
    PieceColor color;
    int coins;
    List<Skill> skills;
}
