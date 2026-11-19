package pl.uam.chess.gamepreparation;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DomainConverterTest {

    @Test
    void copiesPreparationNamesOntoTheGame() {
        PlayerNames names = new DomainConverter().toGame(new Preparation("Anna", "Bartek"));

        assertThat(names.getWhite()).isEqualTo("Anna");
        assertThat(names.getBlack()).isEqualTo("Bartek");
    }
}
