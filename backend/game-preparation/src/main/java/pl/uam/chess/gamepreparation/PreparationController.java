package pl.uam.chess.gamepreparation;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import pl.uam.chess.model.PieceColor;

@RestController
@RequestMapping("/api/preparation")
public class PreparationController {

    private final PreparationService preparationService;

    public PreparationController(PreparationService preparationService) {
        this.preparationService = preparationService;
    }

    @PostMapping("/open")
    public PreparationResponse open(@RequestBody PreparationRequest request) {
        return preparationService.open(request);
    }

    @PostMapping
    public PreparationResponse begin(@RequestBody PreparationRequest request) {
        return preparationService.begin();
    }

    @GetMapping("/skills")
    public List<Skill> allSkills() {
        return preparationService.allSkills();
    }

    @GetMapping("/players/{color}")
    public PrepPlayerDto player(@PathVariable PieceColor color) {
        return preparationService.player(color);
    }

    @PostMapping("/skills/buy")
    public PrepPlayerDto buy(@RequestBody BuySkillRequest request) {
        return preparationService.buy(request.getColor(), request.getSkill());
    }
}
