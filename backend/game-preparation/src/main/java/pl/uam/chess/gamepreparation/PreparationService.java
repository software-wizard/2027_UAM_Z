package pl.uam.chess.gamepreparation;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PreparationService {

    static final String GAME = "/game";
    static final int STARTING_COINS = 10;

    private final PreparationHandoff handoff;
    private final SkillStore skillStore;
    private final Map<PlayerSide, PrepPlayer> players = new EnumMap<>(PlayerSide.class);

    public PreparationService(PreparationHandoff handoff, SkillStore skillStore) {
        this.handoff = handoff;
        this.skillStore = skillStore;
    }

    public PreparationResponse open(PreparationRequest request) {
        players.put(PlayerSide.WHITE, new PrepPlayer(PlayerSide.WHITE, STARTING_COINS));
        players.put(PlayerSide.BLACK, new PrepPlayer(PlayerSide.BLACK, STARTING_COINS));
        return new PreparationResponse("/preparation", request.getWhite(), request.getBlack());
    }

    public PreparationResponse begin() {
        handoff.accept(getPrepPlayer(PlayerSide.WHITE), getPrepPlayer(PlayerSide.BLACK));
        return new PreparationResponse(GAME, null, null);
    }

    public List<Skill> allSkills() {
        return skillStore.getAllSkills();
    }

    public PrepPlayerDto player(PlayerSide color) {
        return view(getPrepPlayer(color));
    }

    public PrepPlayerDto buy(PlayerSide color, String skillName) {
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

    private PrepPlayer getPrepPlayer(PlayerSide color) {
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
