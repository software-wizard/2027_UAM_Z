package pl.uam.chess.gamepreparation;

import org.springframework.stereotype.Component;
import pl.uam.chess.StartGameData;

@Component
public class DomainConverter {

    StartGameData toGame(PrepPlayer aPrepPlayer, PrepPlayer aPrepPlayer1) {
        return new StartGameData(aPrepPlayer.getColor().name(), aPrepPlayer1.getColor().name());
    }
}
