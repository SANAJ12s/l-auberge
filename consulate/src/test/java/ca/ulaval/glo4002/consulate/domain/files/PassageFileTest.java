package ca.ulaval.glo4002.consulate.domain.files;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;

import static org.junit.jupiter.api.Assertions.*;

class PassageFileTest {

    private static final PassageFile SMALLER_VISIT_FILE = new PassageFile("test", 2,
            Dimension.BOUCANIA, 100, 45);
    private static final PassageFile BIGGER_VISIT_FILE = new PassageFile("test", 5,
            Dimension.BOUCANIA, 100, 45);
    private static final int LESSER_THAN = -1;

    @Test
    void whenComparingTwoFiles_thenFileWithSmallerVisitInInferiorToTheOther() {
        assertEquals(LESSER_THAN, SMALLER_VISIT_FILE.compareTo(BIGGER_VISIT_FILE));
    }
}
