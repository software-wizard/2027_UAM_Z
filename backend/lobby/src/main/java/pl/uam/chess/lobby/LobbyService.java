package pl.uam.chess.lobby;

import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LobbyService {

    static final String PREPARATION = "/preparation";
    private static final Set<String> MODES = Set.of("CASUAL", "RANKED", "LOCAL");

    public LobbyRoute enter(String mode) {
        if (mode == null || !MODES.contains(mode)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        return new LobbyRoute(PREPARATION, mode);
    }
}
