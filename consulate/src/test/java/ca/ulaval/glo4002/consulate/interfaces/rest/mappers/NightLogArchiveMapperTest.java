package ca.ulaval.glo4002.consulate.interfaces.rest.mappers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Fact;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.FactItemRequest;
import ca.ulaval.glo4002.consulate.interfaces.rest.dto.request.NightLogsRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;

class NightLogArchiveMapperTest {

    private static final int A_NIGHT = 7;
    private static final String A_TRAVELLER = "EX-02";
    private static final String ANOTHER_TRAVELLER = "EX-01";
    private static final String A_THIRD_TRAVELLER = "EX-03";
    private static final FactItemRequest AN_ADMISSION = new FactItemRequest("TRAVELLER_ADMITTED", A_TRAVELLER,
            "SALARIA", 70, "QUIDAM");
    private static final FactItemRequest A_DEPARTURE = new FactItemRequest("TRAVELLER_LEFT", ANOTHER_TRAVELLER, null,
            0, null);
    private static final FactItemRequest ANOTHER_ADMISSION = new FactItemRequest("TRAVELLER_ADMITTED",
            A_THIRD_TRAVELLER, "HYLEE", 90, "MERFOLK");

    private final NightLogsMapper mapper = new NightLogsMapper(new FactMapper());

    @Test
    void whenMappingRequest_thenNightLogHasTheRequestNight() {
        NightLog nightLog = mapper.toDomain(new NightLogsRequest(A_NIGHT, List.of(AN_ADMISSION)));

        assertEquals(A_NIGHT, nightLog.getNight());
    }

    @Test
    void givenSeveralFacts_whenMappingRequest_thenKeepsTheirOrder() {
        NightLog nightLog = mapper.toDomain(
                new NightLogsRequest(A_NIGHT, List.of(AN_ADMISSION, A_DEPARTURE, ANOTHER_ADMISSION)));

        assertEquals(List.of(A_TRAVELLER, ANOTHER_TRAVELLER, A_THIRD_TRAVELLER),
                nightLog.getFacts().stream().map(Fact::getExistenceNumber).toList());
    }

    @Test
    void givenEmptyNightLog_whenMappingRequest_thenNightLogHasNoFact() {
        NightLog nightLog = mapper.toDomain(new NightLogsRequest(A_NIGHT, List.of()));

        assertEquals(List.of(), nightLog.getFacts());
    }
}
