package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Species;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.PassageFileResponse;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PassageFileMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_VISIT = 1;
    private static final int A_MASS_KG = 75;
    private static final int AN_OPENING_HEARING = 1;

    private final PassageFileMapper mapper = new PassageFileMapper();

    @Test
    void whenMappingPassageFile_thenResponseContainsSpeciesAndDerivedLane() {
        PassageFile passageFile = new PassageFile(
                AN_EXISTENCE_NUMBER,
                A_VISIT,
                HomeDimension.SALARIA,
                A_MASS_KG,
                Species.MENHIR,
                AN_OPENING_HEARING);

        PassageFileResponse response = mapper.toResponse(passageFile);

        assertAll(
                () -> assertEquals(Species.MENHIR, response.species),
                () -> assertEquals(LaneEntryType.CONVOY, response.lane));
    }
}
