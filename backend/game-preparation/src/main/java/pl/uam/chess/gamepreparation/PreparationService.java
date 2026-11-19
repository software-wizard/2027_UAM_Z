package pl.uam.chess.gamepreparation;

import org.springframework.stereotype.Service;
import pl.uam.chess.communication.GameService;

@Service
public class PreparationService {

    static final String GAME = "/game";
    static final String WHITE = "gracz1";
    static final String BLACK = "gracz2";

    private final DomainConverter domainConverter;
    private final GameService gameService;

    public PreparationService(DomainConverter domainConverter, GameService gameService) {
        this.domainConverter = domainConverter;
        this.gameService = gameService;
    }

    public PreparationResponse begin(PreparationRequest request) {
        Preparation preparation = new Preparation(named(request.getWhite(), WHITE), named(request.getBlack(), BLACK));
        PlayerNames names = domainConverter.toGame(preparation);
        gameService.start();
        return new PreparationResponse(GAME, names.getWhite(), names.getBlack());
    }

    private static String named(String value, String fallback) {
        if (value == null || value.isBlank()) {
            return fallback;
        }
        return value.trim();
    }
}
