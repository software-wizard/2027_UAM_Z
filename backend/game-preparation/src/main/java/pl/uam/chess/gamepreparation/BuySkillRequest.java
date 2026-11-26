package pl.uam.chess.gamepreparation;

import lombok.Value;
import pl.uam.chess.model.PieceColor;

@Value
public class BuySkillRequest {
    PieceColor color;
    String skill;
}
