package ca.ulaval.glo4002.consulate.domain;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.FileStatus;
import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DepartureFactTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_MASS_KG = 75;
    private static final int CURRENT_HEARING = 3;

    @Test
    void givenTravellerInStay_whenApplyingDeparture_thenPassageFileIsReadyToBoard() {
        PassageFiles passageFiles = new PassageFiles();
        passageFiles.processTravellerArrival(
                new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.SALARIA, A_MASS_KG, Species.QUIDAM),
                CURRENT_HEARING);
        DepartureFact departureFact = new DepartureFact(AN_EXISTENCE_NUMBER);

        departureFact.applyTo(passageFiles, CURRENT_HEARING);

        assertEquals(FileStatus.TO_BOARD, passageFiles.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getStatus());
    }
}
