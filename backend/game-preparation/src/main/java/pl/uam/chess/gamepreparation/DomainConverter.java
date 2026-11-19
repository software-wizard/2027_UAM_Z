package pl.uam.chess.gamepreparation;

import org.springframework.stereotype.Component;

@Component
public class DomainConverter {

    public PlayerNames toGame(Preparation preparation) {
        return new PlayerNames(preparation.getWhite(), preparation.getBlack());
    }
}
