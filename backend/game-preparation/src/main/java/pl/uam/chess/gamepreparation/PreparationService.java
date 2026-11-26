package pl.uam.chess.gamepreparation;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import pl.uam.chess.StartGameData;
import pl.uam.chess.communication.GameService;
import pl.uam.chess.model.PieceColor;

@Service
public class PreparationService {

    static final String GAME = "/game";
    static final int STARTING_COINS = 10;

    private final DomainConverter domainConverter;
    private final GameService gameService;
    private final SkillStore skillStore;
    private final Map<PieceColor, PrepPlayer> players = new EnumMap<>(PieceColor.class);

    public PreparationService(DomainConverter domainConverter, GameService gameService, SkillStore skillStore) {
        this.domainConverter = domainConverter;
        this.gameService = gameService;
        this.skillStore = skillStore;
    }

    public PreparationResponse open(PreparationRequest request) {
        players.put(PieceColor.WHITE, new PrepPlayer(PieceColor.WHITE, STARTING_COINS));
        players.put(PieceColor.BLACK, new PrepPlayer(PieceColor.BLACK, STARTING_COINS));
        return new PreparationResponse("/preparation", request.getWhite(), request.getBlack());
    }

    public PreparationResponse begin() {
        StartGameData gameData = domainConverter.toGame(players.get(PieceColor.WHITE), players.get(PieceColor.BLACK));
        gameService.start(gameData);
        return new PreparationResponse(GAME, null,null);
    }

    public List<Skill> allSkills() {
        return skillStore.getAllSkills();
    }

    public PrepPlayerDto player(PieceColor color) {
        return view(getPrepPlayer(color));
    }

    public PrepPlayerDto buy(PieceColor color, String skillName) {
        PrepPlayer player = getPrepPlayer(color);
        try {
            skillStore.buySkill(player, skillStore.create(skillName));
        } catch (IllegalArgumentException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        return view(player);
    }

    private PrepPlayerDto view(PrepPlayer player) {
        return new PrepPlayerDto(player.getColor(), player.getCoins(), List.copyOf(player.getSkills()));
    }

    private PrepPlayer getPrepPlayer(PieceColor color) {
        if (color == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown player");
        }
        PrepPlayer player = players.get(color);
        if (player == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown player");
        }
        return player;
    }
}
