package pl.uam.chess.logic.engine;

import org.junit.jupiter.api.Test;
import pl.uam.chess.model.Column;
import pl.uam.chess.model.King;
import pl.uam.chess.model.PieceColor;
import pl.uam.chess.model.Row;
import pl.uam.chess.model.Square;

import static org.assertj.core.api.Assertions.assertThat;

class BoardTest {

    @Test
    void shouldXYZ() {
        Board board = new Board();

        Square kingPlace = new Square(Column.E, Row.R1);
        board.put("KING", PieceColor.WHITE, kingPlace);

        assertThat(board.at(kingPlace).name()).isEqualTo(King.NAME);
    }
}
