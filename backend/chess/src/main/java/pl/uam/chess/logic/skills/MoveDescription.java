package pl.uam.chess.logic.skills;

import pl.uam.chess.logic.move.MovePlayed;
import pl.uam.chess.model.Piece;

final class MoveDescription {

    private MoveDescription() {
    }

    static String of(MovePlayed move) {
        String letter = letter(move.getPiece());
        String capture = move.getCaptured() == null ? "" : "x";
        String action = letter + move.getFrom().notation() + "->" + letter + capture + move.getTo().notation();
        return move.getPiece().color().name() + " " + action;
    }

    private static String letter(Piece piece) {
        return switch (piece.name()) {
            case "KNIGHT" -> "K";
            case "QUEEN" -> "q";
            case "KING" -> "k";
            case "ROOK" -> "R";
            case "BISHOP" -> "B";
            case "PAWN" -> "P";
            default -> piece.name().substring(0, 1);
        };
    }
}
