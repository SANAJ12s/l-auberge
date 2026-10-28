package ca.ulaval.glo4002.consulate.interfaces.rest.dto.response.hearing;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LastHearingResponseTest {

    private static final int A_HEARING_NUMBER = 3;
    private static final List<Integer> NIGHTS_READ = List.of(4, 5);
    private static final String AN_EXISTENCE_NUMBER = "EX-01";
    private static final String A_DIMENSION = "SALARIA";
    private static final int AN_ENTRY_QUOTA = 2;
    private static final int A_QUOTA_USED = 1;
    private static final int A_QUOTA_LOST = 1;
    private static final BigDecimal A_FEE = new BigDecimal("500.00");

    @Test
    void givenMutableLists_whenCreatingResponse_thenKeepsSnapshotOfReport() {
        List<Integer> nightsRead = new ArrayList<>(NIGHTS_READ);
        List<String> boardedTravellers = new ArrayList<>(List.of(AN_EXISTENCE_NUMBER));
        CrossingResponse crossing = new CrossingResponse(
                A_DIMENSION,
                "PORTAL",
                AN_ENTRY_QUOTA,
                A_QUOTA_USED,
                A_QUOTA_LOST,
                boardedTravellers,
                A_FEE,
                "PER_TRAVELLER",
                A_FEE,
                A_FEE);
        List<CrossingResponse> crossings = new ArrayList<>(List.of(crossing));

        LastHearingResponse response = new LastHearingResponse(A_HEARING_NUMBER, nightsRead, crossings, A_FEE);
        nightsRead.clear();
        boardedTravellers.clear();
        crossings.clear();

        assertEquals(NIGHTS_READ, response.nightsRead());
        assertEquals(List.of(AN_EXISTENCE_NUMBER), response.crossings().getFirst().boardedTravellers());
        assertEquals(List.of(crossing), response.crossings());
    }
}
