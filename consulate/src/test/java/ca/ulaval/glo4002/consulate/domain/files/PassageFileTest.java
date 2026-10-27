package ca.ulaval.glo4002.consulate.domain.files;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;

import static org.junit.jupiter.api.Assertions.*;

class PassageFileTest {

    private static final Species A_SPECIES = Species.QUIDAM;
    private static final PassageFile SMALLER_VISIT_FILE = new PassageFile("test", 2, HomeDimension.BOUCANIA, 100,
            A_SPECIES, 45);
    private static final PassageFile BIGGER_VISIT_FILE = new PassageFile("test", 5, HomeDimension.BOUCANIA, 100,
            A_SPECIES, 45);
    private static final int LESSER_THAN = -1;

    @Test
    void whenComparingTwoFiles_thenFileWithSmallerVisitInInferiorToTheOther() {
        assertEquals(LESSER_THAN, SMALLER_VISIT_FILE.compareTo(BIGGER_VISIT_FILE));
    }

    @Test
    void whenMarkingFileAsBoarded_thenClosesFileWithHearingAndExactFee() {
        PassageFile file = new PassageFile("EX-01", 1, HomeDimension.SALARIA, 75, A_SPECIES, 1);
        BigDecimal fee = new BigDecimal("33.33");

        file.markAsBoarded(4, fee);

        assertAll(
                () -> assertEquals(FileStatus.CLOSED, file.getStatus()),
                () -> assertEquals(4, file.getBoardedAtHearing()),
                () -> assertEquals(fee, file.getFeePaid()));
    }
}
