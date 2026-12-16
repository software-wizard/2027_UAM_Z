package pl.uam.chess.logic.engine;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import lombok.Getter;
import pl.uam.chess.StartGameData;
import pl.uam.chess.logic.PlayerInfo;
import pl.uam.chess.logic.move.CastlingHandler;
import pl.uam.chess.logic.move.EnPassantHandler;
import pl.uam.chess.logic.move.LegalMovesCalculator;
import pl.uam.chess.logic.move.MovePlayed;
import pl.uam.chess.logic.move.MoveRequested;
import pl.uam.chess.logic.move.SelectionHandler;
import pl.uam.chess.logic.skills.GameSkill;
import pl.uam.chess.logic.skills.HistoryNote;
import pl.uam.chess.logic.skills.MoveHistorySkill;
import pl.uam.chess.model.Column;
import pl.uam.chess.model.LegalMove;
import pl.uam.chess.model.Piece;
import pl.uam.chess.model.PieceColor;
import pl.uam.chess.model.Row;
import pl.uam.chess.model.Square;

public final class GameSession {

    private final SkillCaster skills = new SkillCaster();
    private final EventBus events = new EventBus();
    private final Game game;
    private final SelectionManager selectionManager = new SelectionManager();
    private final MateCalculator mateCalculator;
    private final Board board;
    @Getter
    private PlayerInfo white;
    @Getter
    private PlayerInfo black;
    private final List<HistoryNote> history = new ArrayList<>();
    private String feedback;
    private Square marked;

    public GameSession(StartGameData aGameData) {
        this(new Board(), new StartingSetup(), bus -> {
        });
        if (aGameData.getWhite() != null) {
            white = aGameData.getWhite();
        }
        if (aGameData.getBlack() != null) {
            black = aGameData.getBlack();
        }
        white = withHistory(white);
        black = withHistory(black);
        bind(white);
        bind(black);
    }

    private PlayerInfo withHistory(PlayerInfo player) {
        if (player.find(MoveHistorySkill.NAME).isPresent()) {
            return player;
        }
        List<GameSkill> skills = new ArrayList<>(player.getSkills());
        skills.add(new MoveHistorySkill());
        return new PlayerInfo(player.getName(), skills, player.getEnergy());
    }

    GameSession(Board board, PositionSetup setup, Consumer<EventBus> extend) {
        this.board = board;
        white = new PlayerInfo("WHITE", List.of());
        black = new PlayerInfo("BLACK", List.of());
        game = new Game(board, setup);
        LegalMovesCalculator legalMovesCalculator = new LegalMovesCalculator(game);
        mateCalculator = new MateCalculator(board, game, legalMovesCalculator);
        SelectionHandler selectionHandler = new SelectionHandler(selectionManager, legalMovesCalculator);
        events.subscribe(SquareClicked.class, new ClickDispatcher(board::at, game::myMove, selectionManager, mateCalculator::isMate, events)::onClick);
        events.subscribe(PieceSelected.class, selectionHandler::onSelected);
        events.subscribe(MoveRequested.class, new MoveHandler(board, game, events)::onRequested);
        events.subscribe(MovePlayed.class, selectionHandler::onPlayed);
        events.subscribe(MovePlayed.class, this::onMovePlayed);
        events.subscribe(MovePlayed.class, new CastlingHandler(game.rule(CastlingRights.class))::onPlayed);
        events.subscribe(MovePlayed.class, new EnPassantHandler(game.rule(EnPassant.class))::onPlayed);
        extend.accept(events);
    }

    public void click(Column column, Row row) {
        Square square = column == null || row == null ? null : Square.at(column, row);
        events.publish(new SquareClicked(square));
    }

    public void useSkill(String skillName, Square target) {
        skills.cast(this, skillName, target);
    }

    public Piece pieceAt(Square square) {
        return game.pieceAt(square);
    }

    public PieceColor turn() {
        return game.turn();
    }

    public Square selected() {
        return selectionManager.square();
    }

    public List<LegalMove> legalMoves() {
        return selectionManager.legalMoves().moves();
    }

    public boolean mate() {
        return mateCalculator.isMate();
    }

    public List<HistoryNote> history() {
        return List.copyOf(history);
    }

    public void recordSkill(PieceColor side, String skillName, Square target) {
        history.add(new HistoryNote(side, skillName, target));
    }

    public String feedback() {
        return feedback;
    }

    public Square marked() {
        return marked;
    }

    public void mark(Square square) {
        this.marked = square;
    }

    public void clearMark() {
        this.marked = null;
    }

    public void showFeedback(String feedback) {
        this.feedback = feedback;
    }

    private void bind(PlayerInfo player) {
        for (GameSkill skill : player.getSkills()) {
            skill.bind(this);
        }
    }

    public PlayerInfo player(PieceColor color) {
        return color == PieceColor.WHITE ? white : black;
    }

    public PlayerInfo playerToMove() {
        return player(game.turn());
    }

    public void passTurn() {
        PieceColor next = game.turn().opposite();
        game.setTurn(next);
        player(next).gain(1);
    }

    private void onMovePlayed(MovePlayed event) {
        history.add(new HistoryNote(event));
        feedback = null;
        marked = null;
        passTurn();
    }
}
