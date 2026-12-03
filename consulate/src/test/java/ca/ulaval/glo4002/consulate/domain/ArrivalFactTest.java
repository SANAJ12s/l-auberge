package ca.ulaval.glo4002.consulate.domain;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ArrivalFactTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_MASS_KG = 75;
    private static final int CURRENT_HEARING = 3;

    @Test
    void givenNewTraveller_whenApplyingArrival_thenOpensPassageFileAtCurrentHearing() {
        PassageFileArchive passageFileArchive = new PassageFileArchive();
        ArrivalFact arrivalFact = new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.SALARIA, A_MASS_KG,
                Species.QUIDAM);

        arrivalFact.applyTo(passageFileArchive, CURRENT_HEARING);

        assertEquals(CURRENT_HEARING,
                passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getOpenedAtHearing());
    }
}
