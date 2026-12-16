package pl.uam.chess.gamepreparation;

import lombok.Value;

@Value
public class BuySkillRequest {
    PlayerSide color;
    String skill;
}
