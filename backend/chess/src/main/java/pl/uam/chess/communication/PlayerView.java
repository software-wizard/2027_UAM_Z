package pl.uam.chess.communication;

import java.util.List;
import lombok.Value;

@Value
public class PlayerView {
    int energy;
    List<SkillView> skills;
}
