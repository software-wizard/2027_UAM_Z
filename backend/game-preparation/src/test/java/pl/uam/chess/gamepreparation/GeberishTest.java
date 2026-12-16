package pl.uam.chess.gamepreparation;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static pl.uam.chess.gamepreparation.PlayerSide.WHITE;

class GeberishTest {

    @Test
    void x(){
        final Map<PlayerSide, PrepPlayer> players = new EnumMap<>(PlayerSide.class);
        PrepPlayer player = new PrepPlayer(WHITE, 10);
        players.put(WHITE, player);

        SkillStore skillStore = new SkillStore();

        skillStore.buySkill(player, new Skill("a", 5, 0, "sample description"));
        assertThat(player.getSkills()).hasSize(1);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> skillStore.buySkill(player, new Skill("b", 10, 0, "description")));
        assertThat(player.getSkills()).hasSize(1);

        assertThat(players.get(WHITE).getCoins()).isEqualTo(5);
    }

}