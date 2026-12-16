package pl.uam;

import org.springframework.web.bind.annotation.*;
import pl.uam.chess.StartGameData;
import pl.uam.chess.communication.ClickRequest;
import pl.uam.chess.communication.GameService;
import pl.uam.chess.communication.GameView;

@RestController
@RequestMapping("/api/game")
public class GameStarterController {

    private final GameService gameService;

    public GameStarterController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public GameView game() {
        return gameService.view();
    }

    @PostMapping("/start")
    public GameView click(@RequestBody ClickRequest request) {
        return gameService.click(request.getColumn(), request.getRow());
    }

    @PostMapping
    public GameView start(StartGameData gameData) {
        return gameService.start(gameData);
    }
}
