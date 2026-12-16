package pl.uam.chess.communication;

import java.util.List;
import java.util.Map;
import lombok.Value;

@Value
public class GameView {
    Map<String, PieceView> board;
    String turn;
    SquareView selected;
    List<MoveView> legalMoves;
    PlayerView playerWhite;
    PlayerView playerBlack;
    String feedback;
    boolean mate;
    SquareView marked;
}
