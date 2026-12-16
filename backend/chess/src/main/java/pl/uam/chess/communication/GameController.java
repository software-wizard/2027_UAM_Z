package pl.uam.chess.communication;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.uam.chess.StartGameData;

@RestController
@RequestMapping("/api/game")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public GameView game() {
        return gameService.view();
    }

    @PostMapping("/click")
    public GameView click(@RequestBody ClickRequest request) {
        return gameService.click(request.getColumn(), request.getRow());
    }

    @PostMapping("/skills/use")
    public GameView useSkill(@RequestBody UseSkillRequest request) {
        return gameService.useSkill(request.getSkill(), request.getColumn(), request.getRow());
    }

    @PostMapping
    public GameView start(StartGameData gameData) {
        return gameService.start(gameData);
    }
}
