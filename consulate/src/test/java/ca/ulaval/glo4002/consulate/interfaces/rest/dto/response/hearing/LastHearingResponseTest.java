package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LastHearingResponseTest {

    @Test
    void givenMutableLists_whenCreatingResponse_thenKeepsSnapshotOfReport() {
        List<Integer> nightsRead = new ArrayList<>(List.of(4, 5));
        List<String> boardedTravellers = new ArrayList<>(List.of("EX-01"));
        CrossingResponse crossing = new CrossingResponse(
                "SALARIA",
                2,
                1,
                1,
                boardedTravellers,
                new BigDecimal("500.00"),
                new BigDecimal("500.00"),
                new BigDecimal("500.00"));
        List<CrossingResponse> crossings = new ArrayList<>(List.of(crossing));

        LastHearingResponse response = new LastHearingResponse(
                3, nightsRead, crossings, new BigDecimal("500.00"));
        nightsRead.clear();
        boardedTravellers.clear();
        crossings.clear();

        assertEquals(List.of(4, 5), response.nightsRead());
        assertEquals(List.of("EX-01"), response.crossings().getFirst().boardedTravellers());
        assertEquals(1, response.crossings().size());
    }
}
