package pl.uam.chess.gamepreparation;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class PrepPlayer {
    private final PlayerSide color;
    private final List<Skill> skills = new ArrayList<>();
    private int coins;

    public PrepPlayer(PlayerSide color, int coins) {
        this.color = color;
        this.coins = coins;
    }

    private void pay(Skill skill) {
        if (getCoins() < skill.getCost()) {
            throw new IllegalArgumentException("Not enough coins");
        }
        coins = coins - skill.getCost();
    }

    public void buy(Skill skill) {
        pay(skill);
        getSkills().add(skill);
    }
}
