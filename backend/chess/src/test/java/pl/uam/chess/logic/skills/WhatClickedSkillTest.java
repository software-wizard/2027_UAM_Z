package pl.uam.chess.logic.skills;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import pl.uam.chess.StartGameData;
import pl.uam.chess.communication.GameService;
import pl.uam.chess.communication.GameView;
import pl.uam.chess.logic.PlayerInfo;
import pl.uam.chess.model.Column;
import pl.uam.chess.model.Row;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class WhatClickedSkillTest {

    @Test
    void reportsTheClickedSquareAndMarksIt() {
        GameService service = game(List.of(new WhatClickedSkill()), List.of());

        GameView revealed = service.useSkill("WHAT_CLICKED", Column.E, Row.R4);

        assertThat(revealed.getTurn()).isEqualTo("BLACK");
        assertThat(revealed.getPlayerWhite().getEnergy()).isEqualTo(4);
        assertThat(revealed.getPlayerBlack().getEnergy()).isEqualTo(6);
        assertThat(revealed.getFeedback()).isEqualTo("Kliknięto E4");
        assertThat(revealed.getMarked().getColumn()).isEqualTo(Column.E);
        assertThat(revealed.getMarked().getRow()).isEqualTo(Row.R4);
        assertThat(revealed.getPlayerWhite().getSkills().get(0).isTargetsSquare()).isTrue();
    }

    @Test
    void rejectsUseWithoutASquare() {
        GameService service = game(List.of(new WhatClickedSkill()), List.of());

        assertThatThrownBy(() -> service.useSkill("WHAT_CLICKED", null, null))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Wskaż jedno pole");

        GameView view = service.view();
        assertThat(view.getTurn()).isEqualTo("WHITE");
        assertThat(view.getPlayerWhite().getEnergy()).isEqualTo(5);
        assertThat(view.getFeedback()).isNull();
        assertThat(view.getMarked()).isNull();
    }

    @Test
    void nextMoveClearsTheMark() {
        GameService service = game(List.of(new WhatClickedSkill()), List.of());
        service.useSkill("WHAT_CLICKED", Column.D, Row.R5);

        service.click(Column.E, Row.R7);
        service.click(Column.E, Row.R5);

        GameView view = service.view();
        assertThat(view.getFeedback()).isNull();
        assertThat(view.getMarked()).isNull();
    }

    private GameService game(List<GameSkill> whiteSkills, List<GameSkill> blackSkills) {
        GameService service = new GameService();
        service.start(new StartGameData(
                new PlayerInfo("WHITE", whiteSkills),
                new PlayerInfo("BLACK", blackSkills)));
        return service;
    }
}
