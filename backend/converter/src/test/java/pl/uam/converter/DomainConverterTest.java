package pl.uam.converter;

import org.junit.jupiter.api.Test;
import pl.uam.chess.communication.GameService;
import pl.uam.chess.communication.GameView;
import pl.uam.chess.communication.SkillView;
import pl.uam.chess.gamepreparation.PlayerSide;
import pl.uam.chess.gamepreparation.PrepPlayer;
import pl.uam.chess.gamepreparation.Skill;

import static org.assertj.core.api.Assertions.assertThat;

class DomainConverterTest {

    @Test
    void translatedPreparationStartsAChessGame() {
        PrepPlayer white = new PrepPlayer(PlayerSide.WHITE, 10);
        white.buy(new Skill("WHAT_CLICKED", 1, 1, "opis"));
        PrepPlayer black = new PrepPlayer(PlayerSide.BLACK, 10);

        GameView view = new GameService().start(new DomainConverter().toGame(white, black));

        assertThat(view.getTurn()).isEqualTo("WHITE");
        assertThat(view.getBoard()).isNotEmpty();
        assertThat(view.isMate()).isFalse();
        assertThat(view.getPlayerWhite().getEnergy()).isEqualTo(5);
        assertThat(view.getPlayerWhite().getSkills()).extracting(SkillView::getName)
                .containsExactly("WHAT_CLICKED", "MOVE_HISTORY");
        assertThat(view.getPlayerBlack().getEnergy()).isEqualTo(5);
        assertThat(view.getPlayerBlack().getSkills()).extracting(SkillView::getName).containsExactly("MOVE_HISTORY");
        assertThat(view.getFeedback()).isNull();
    }
}
