package pl.uam.chess.communication;

import lombok.Value;

@Value
public class SkillView {
    String name;
    int energyCost;
    String description;
    boolean targetsSquare;
}
