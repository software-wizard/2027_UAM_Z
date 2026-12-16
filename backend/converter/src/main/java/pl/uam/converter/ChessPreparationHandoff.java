package pl.uam.converter;

import org.springframework.stereotype.Component;
import pl.uam.chess.communication.GameService;
import pl.uam.chess.gamepreparation.PreparationHandoff;
import pl.uam.chess.gamepreparation.PrepPlayer;

@Component
public class ChessPreparationHandoff implements PreparationHandoff {

    private final GameService gameService;
    private final DomainConverter domainConverter = new DomainConverter();

    public ChessPreparationHandoff(GameService gameService) {
        this.gameService = gameService;
    }

    @Override
    public void accept(PrepPlayer white, PrepPlayer black) {
        gameService.start(domainConverter.toGame(white, black));
    }
}
