package pl.uam.chess;

import lombok.Value;
import pl.uam.chess.logic.PlayerInfo;

@Value
public class StartGameData {
    PlayerInfo white;
    PlayerInfo black;
}
