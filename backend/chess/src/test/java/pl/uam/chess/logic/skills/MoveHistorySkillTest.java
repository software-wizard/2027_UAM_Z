package pl.uam.chess.logic.skills;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import pl.uam.chess.StartGameData;
import pl.uam.chess.communication.GameService;
import pl.uam.chess.communication.GameView;
import pl.uam.chess.communication.SkillView;
import pl.uam.chess.logic.PlayerInfo;
import pl.uam.chess.model.Column;
import pl.uam.chess.model.Row;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MoveHistorySkillTest {

    @Test
    void bothPlayersStartWithMoveHistory() {
        GameView view = game(List.of(), List.of()).view();

        assertThat(view.getPlayerWhite().getSkills()).extracting(SkillView::getName).containsExactly("MOVE_HISTORY");
        assertThat(view.getPlayerBlack().getSkills()).extracting(SkillView::getName).containsExactly("MOVE_HISTORY");
        assertThat(view.getPlayerWhite().getSkills().get(0).getEnergyCost()).isEqualTo(2);
    }

    @Test
    void revealsWhoMovedAndPassesTheTurn() {
        GameService service = game(List.of(), List.of());

        move(service, Column.E, Row.R2, Column.E, Row.R4);
        GameView afterMove = service.view();
        assertThat(afterMove.getTurn()).isEqualTo("BLACK");
        assertThat(afterMove.getPlayerWhite().getEnergy()).isEqualTo(5);
        assertThat(afterMove.getPlayerBlack().getEnergy()).isEqualTo(6);

        GameView revealed = service.useSkill("MOVE_HISTORY", null, null);

        assertThat(revealed.getTurn()).isEqualTo("WHITE");
        assertThat(revealed.getPlayerBlack().getEnergy()).isEqualTo(4);
        assertThat(revealed.getPlayerWhite().getEnergy()).isEqualTo(6);
        assertThat(revealed.getFeedback()).isEqualTo("WHITE PE2->PE4");

        move(service, Column.D, Row.R2, Column.D, Row.R4);
        assertThat(service.view().getFeedback()).isNull();
    }

    @Test
    void namesACaptureWithTheSideThatMoved() {
        GameService service = game(List.of(), List.of());
        move(service, Column.E, Row.R2, Column.E, Row.R4);
        move(service, Column.D, Row.R7, Column.D, Row.R5);
        move(service, Column.E, Row.R4, Column.D, Row.R5);

        GameView revealed = service.useSkill("MOVE_HISTORY", null, null);

        assertThat(revealed.getFeedback()).isEqualTo("WHITE PE2->PE4\nBLACK PD7->PD5\nWHITE PE4->PxD5");
    }

    @Test
    void ordinaryMoveGivesEnergyToThePlayerWhoReceivesTheTurn() {
        GameService service = game(List.of(), List.of());

        move(service, Column.E, Row.R2, Column.E, Row.R4);

        GameView view = service.view();
        assertThat(view.getTurn()).isEqualTo("BLACK");
        assertThat(view.getPlayerWhite().getEnergy()).isEqualTo(PlayerInfo.STARTING_ENERGY);
        assertThat(view.getPlayerBlack().getEnergy()).isEqualTo(PlayerInfo.STARTING_ENERGY + 1);
    }

    @Test
    void rejectsUseWhenNothingHasMoved() {
        GameService service = game(List.of(), List.of());

        assertThatThrownBy(() -> service.useSkill("MOVE_HISTORY", null, null))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Nie ma jeszcze ruchu do pokazania");

        GameView view = service.view();
        assertThat(view.getTurn()).isEqualTo("WHITE");
        assertThat(view.getPlayerWhite().getEnergy()).isEqualTo(5);
        assertThat(view.getFeedback()).isNull();
    }

    @Test
    void listsCastSkillsBesideMoves() {
        GameService service = game(List.of(), List.of(new WhatClickedSkill()));
        move(service, Column.E, Row.R2, Column.E, Row.R4);
        service.useSkill("WHAT_CLICKED", Column.D, Row.R5);

        GameView revealed = service.useSkill("MOVE_HISTORY", null, null);

        assertThat(revealed.getFeedback()).isEqualTo("WHITE PE2->PE4\nBLACK WHAT_CLICKED D5");

        GameView later = service.useSkill("MOVE_HISTORY", null, null);

        assertThat(later.getFeedback()).isEqualTo(
                "WHITE PE2->PE4\nBLACK WHAT_CLICKED D5\nWHITE MOVE_HISTORY");
    }

    @Test
    void spendsTwoEnergy() {
        GameService service = game(List.of(), List.of());
        move(service, Column.E, Row.R2, Column.E, Row.R4);
        move(service, Column.E, Row.R7, Column.E, Row.R5);

        GameView revealed = service.useSkill("MOVE_HISTORY", null, null);

        assertThat(revealed.getPlayerWhite().getEnergy()).isEqualTo(4);
        assertThat(revealed.getFeedback()).isEqualTo("WHITE PE2->PE4\nBLACK PE7->PE5");
    }

    private GameService game(List<GameSkill> whiteSkills, List<GameSkill> blackSkills) {
        GameService service = new GameService();
        service.start(new StartGameData(
                new PlayerInfo("WHITE", whiteSkills),
                new PlayerInfo("BLACK", blackSkills)));
        return service;
    }

    private void move(GameService service, Column fromColumn, Row fromRow, Column toColumn, Row toRow) {
        service.click(fromColumn, fromRow);
        service.click(toColumn, toRow);
    }
}
