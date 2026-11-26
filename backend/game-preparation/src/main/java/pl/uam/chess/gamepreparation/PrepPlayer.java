package pl.uam.chess.gamepreparation;

import lombok.AllArgsConstructor;
import lombok.Getter;
import pl.uam.chess.model.PieceColor;

import java.util.ArrayList;
import java.util.List;

@Getter
@AllArgsConstructor
public class PrepPlayer {
    private PieceColor color;
    private final List<Skill> skills = new ArrayList<>();
    private int coins;

    List<Skill> getSkills() {
        return skills;
    }

    private void pay(Skill skill) {
        if(getCoins() < skill.getCost()){
            throw new IllegalArgumentException("Not enough coins");
        }
        coins = coins - skill.getCost();
    }

    void buy(Skill skill) {
        pay(skill);
        getSkills().add(skill);
    }
}
