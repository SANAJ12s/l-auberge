package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EntryRulesTest {

    private static final Piece A_CROSSING_FEE = new Piece(new BigDecimal("100.00"));
    private static final int NO_QUOTA = 0;
    private static final int AN_ODD_QUOTA = 5;
    private static final int ITS_ROUNDED_UP_DEPARTURE_THRESHOLD = 3;
    private static final int A_LARGE_EVEN_ENTRY_QUOTA = 21498760;
    private static final int A_LARGE_ODD_ENTRY_QUOTA = 21498761;

    @Test
    void givenEvenQuota_whenCalculatingDepartureThreshold_thenIsHalfTheQuota() {
        assertEquals(A_LARGE_EVEN_ENTRY_QUOTA / 2, rulesWithQuota(A_LARGE_EVEN_ENTRY_QUOTA).departureThreshold());
    }

    @Test
    void givenOddQuota_whenCalculatingDepartureThreshold_thenIsHalfTheQuotaRoundedUp() {
        assertEquals(A_LARGE_ODD_ENTRY_QUOTA / 2 + 1, rulesWithQuota(A_LARGE_ODD_ENTRY_QUOTA).departureThreshold());
    }

    @Test
    void givenSmallOddQuota_whenCalculatingDepartureThreshold_thenIsHalfTheQuotaRoundedUp() {
        assertEquals(ITS_ROUNDED_UP_DEPARTURE_THRESHOLD, rulesWithQuota(AN_ODD_QUOTA).departureThreshold());
    }

    @Test
    void givenNoQuota_whenCalculatingDepartureThreshold_thenIsZero() {
        assertEquals(NO_QUOTA, rulesWithQuota(NO_QUOTA).departureThreshold());
    }

    private EntryRules rulesWithQuota(int entryQuota) {
        return new EntryRules(entryQuota, A_CROSSING_FEE);
    }
}
