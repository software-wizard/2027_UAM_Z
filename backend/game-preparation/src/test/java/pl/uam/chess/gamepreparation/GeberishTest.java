package pl.uam.chess.gamepreparation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.*;

class GeberishTest {

    @Test
    void x(){
        PrepPlayer player = new PrepPlayer("Player", 10);
        SkillStore skillStore= new SkillStore();

        skillStore.buySkill(player, new Skill("a", 5, "sample description"));
        assertThat(player.getSkills()).hasSize(1);

        assertThatIllegalArgumentException()
                .isThrownBy(() -> skillStore.buySkill(player, new Skill("b", 10, "description")));
        assertThat(player.getSkills()).hasSize(1);

    }
}