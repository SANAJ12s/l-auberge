package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.species.Menhir;
import ca.ulaval.glo4002.consulate.domain.species.Species;
import ca.ulaval.glo4002.consulate.interfaces.configuration.CustomJsonProvider;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.PassageFileResponse;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PassageFileMapperTest {

    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final int A_VISIT = 1;
    private static final int A_MASS_KG = 75;
    private static final Species MENHIR = new Menhir();
    private static final int AN_OPENING_HEARING = 1;
    private static final int A_BOARDING_HEARING = 3;
    private static final BigDecimal A_FEE_PAID = new BigDecimal("33.33");

    private final PassageFileMapper mapper = new PassageFileMapper();

    @Test
    void whenMappingPassageFile_thenResponseContainsSpeciesAndDerivedLane() {
        PassageFile passageFile = new PassageFile(
                AN_EXISTENCE_NUMBER,
                A_VISIT,
                HomeDimension.SALARIA,
                A_MASS_KG,
                MENHIR,
                AN_OPENING_HEARING);

        PassageFileResponse response = mapper.toResponse(passageFile);

        assertAll(
                () -> assertEquals("MENHIR", response.species),
                () -> assertEquals(LaneEntryType.CONVOY, response.lane));
    }

    @Test
    void whenSerializingMappedPassageFile_thenSpeciesAndLaneAreUppercaseStrings() {
        ObjectMapper objectMapper = new CustomJsonProvider().getContext(PassageFileResponse.class);

        JsonNode json = objectMapper.valueToTree(mapper.toResponse(createPassageFile()));

        assertAll(
                () -> assertEquals("MENHIR", json.get("species").textValue()),
                () -> assertEquals("CONVOY", json.get("lane").textValue()));
    }

    @Test
    void givenBoardedFile_whenMappingPassageFile_thenFeePaidIsItsAmount() {
        PassageFile passageFile = createPassageFile();
        passageFile.markAsBoarded(A_BOARDING_HEARING, new Piece(A_FEE_PAID));

        PassageFileResponse response = mapper.toResponse(passageFile);

        assertEquals(A_FEE_PAID, response.feePaid);
    }

    @Test
    void givenFileNotBoarded_whenMappingPassageFile_thenFeePaidIsNull() {
        PassageFileResponse response = mapper.toResponse(createPassageFile());

        assertNull(response.feePaid);
    }

    private PassageFile createPassageFile() {
        return new PassageFile(
                AN_EXISTENCE_NUMBER,
                A_VISIT,
                HomeDimension.SALARIA,
                A_MASS_KG,
                MENHIR,
                AN_OPENING_HEARING);
    }
}
