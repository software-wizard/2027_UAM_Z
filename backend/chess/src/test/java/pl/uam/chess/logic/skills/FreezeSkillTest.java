package pl.uam.chess.logic.skills;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FreezeSkillTest {

    @Test
    void freezeIsNotAvailableInTheGameYet() {
        GameSkill skill = new GameSkillFactory().create("FREEZE");

        assertThat(skill.name()).isEqualTo("FREEZE");
        assertThatThrownBy(() -> skill.use(List.of()))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage(UnavailableSkill.NOT_READY);
    }
}
