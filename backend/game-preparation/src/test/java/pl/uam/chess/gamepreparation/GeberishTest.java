package pl.uam.chess.gamepreparation;

import org.junit.jupiter.api.Test;
import pl.uam.chess.model.PieceColor;

import java.util.EnumMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;
import static pl.uam.chess.model.PieceColor.WHITE;

class GeberishTest {

    @Test
    void x(){
        final Map<PieceColor, PrepPlayer> players = new EnumMap<>(PieceColor.class);
        PrepPlayer player = new PrepPlayer(WHITE, 10);
        players.put(WHITE, player);

        SkillStore skillStore = new SkillStore();

        skillStore.buySkill(player, new Skill("a", 5, "sample description"));
        assertThat(player.getSkills()).hasSize(1);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> skillStore.buySkill(player, new Skill("b", 10, "description")));
        assertThat(player.getSkills()).hasSize(1);

        assertThat(players.get(WHITE).getCoins()).isEqualTo(5);
    }

}