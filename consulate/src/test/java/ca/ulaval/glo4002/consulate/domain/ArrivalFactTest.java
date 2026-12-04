package ca.ulaval.glo4002.consulate.domain;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;
import ca.ulaval.glo4002.consulate.domain.species.Quidam;
import ca.ulaval.glo4002.consulate.domain.species.Species;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArrivalFactTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_MASS_KG = 75;
    private static final int CURRENT_HEARING = 3;
    private static final Species A_SPECIES = new Quidam();

    @Test
    void givenNewTraveller_whenApplyingArrival_thenOpensPassageFileAtCurrentHearing() {
        PassageFileArchive passageFileArchive = new PassageFileArchive();
        ArrivalFact arrivalFact = new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.SALARIA, A_MASS_KG,
                A_SPECIES);

        arrivalFact.applyTo(passageFileArchive, CURRENT_HEARING);

        assertEquals(CURRENT_HEARING,
                passageFileArchive.getCurrentPassageFile(AN_EXISTENCE_NUMBER).getOpenedAtHearing());
    }

    @Test
    void givenUnknownSpecies_whenApplyingArrival_thenOpensNoPassageFile() {
        PassageFileArchive passageFileArchive = new PassageFileArchive();
        ArrivalFact arrivalFact = new ArrivalFact(AN_EXISTENCE_NUMBER, HomeDimension.SALARIA, A_MASS_KG, null);

        arrivalFact.applyTo(passageFileArchive, CURRENT_HEARING);

        assertTrue(passageFileArchive.getAllPassageFiles().isEmpty());
    }

    @Test
    void givenUnknownDimension_whenApplyingArrival_thenOpensNoPassageFile() {
        PassageFileArchive passageFileArchive = new PassageFileArchive();
        ArrivalFact arrivalFact = new ArrivalFact(AN_EXISTENCE_NUMBER, null, A_MASS_KG, A_SPECIES);

        arrivalFact.applyTo(passageFileArchive, CURRENT_HEARING);

        assertTrue(passageFileArchive.getAllPassageFiles().isEmpty());
    }
}
