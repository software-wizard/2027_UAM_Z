package pl.uam.chess.gamepreparation;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public class Skill {
    private String name;
    private int cost;
    private int energyCost;
    private String description;
}
