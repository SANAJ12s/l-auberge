package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.departure;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HalfQuotaDepartureRuleTest {

    private static final Piece A_CROSSING_FEE = new Piece(new BigDecimal("100.00"));
    private static final int NO_QUOTA = 0;
    private static final int AN_EVEN_QUOTA = 4;
    private static final int ITS_DEPARTURE_THRESHOLD = 2;
    private static final int AN_ODD_QUOTA = 5;
    private static final int ITS_ROUNDED_UP_DEPARTURE_THRESHOLD = 3;
    private static final int A_LARGE_EVEN_ENTRY_QUOTA = 21498760;
    private static final int A_LARGE_ODD_ENTRY_QUOTA = 21498761;

    private final HalfQuotaDepartureRule rule = new HalfQuotaDepartureRule();

    @Test
    void givenEvenQuota_whenCalculatingThreshold_thenIsHalfTheQuota() {
        assertEquals(A_LARGE_EVEN_ENTRY_QUOTA / 2, rule.calculateThreshold(rulesWithQuota(A_LARGE_EVEN_ENTRY_QUOTA)));
    }

    @Test
    void givenOddQuota_whenCalculatingThreshold_thenIsHalfTheQuotaRoundedUp() {
        assertEquals(A_LARGE_ODD_ENTRY_QUOTA / 2 + 1, rule.calculateThreshold(rulesWithQuota(A_LARGE_ODD_ENTRY_QUOTA)));
    }

    @Test
    void givenSmallOddQuota_whenCalculatingThreshold_thenIsHalfTheQuotaRoundedUp() {
        assertEquals(ITS_ROUNDED_UP_DEPARTURE_THRESHOLD, rule.calculateThreshold(rulesWithQuota(AN_ODD_QUOTA)));
    }

    @Test
    void givenNoQuota_whenCalculatingThreshold_thenIsZero() {
        assertEquals(NO_QUOTA, rule.calculateThreshold(rulesWithQuota(NO_QUOTA)));
    }

    @Test
    void givenQuotaUsedBelowThreshold_whenCheckingDeparture_thenDoesNotDepart() {
        assertFalse(rule.allowsDeparture(ITS_DEPARTURE_THRESHOLD - 1, rulesWithQuota(AN_EVEN_QUOTA)));
    }

    @Test
    void givenQuotaUsedReachingThreshold_whenCheckingDeparture_thenDeparts() {
        assertTrue(rule.allowsDeparture(ITS_DEPARTURE_THRESHOLD, rulesWithQuota(AN_EVEN_QUOTA)));
    }

    @Test
    void givenOddQuotaAndQuotaUsedJustBelowHalf_whenCheckingDeparture_thenDoesNotDepart() {
        assertFalse(rule.allowsDeparture(ITS_ROUNDED_UP_DEPARTURE_THRESHOLD - 1, rulesWithQuota(AN_ODD_QUOTA)));
    }

    @Test
    void givenNoQuota_whenCheckingDeparture_thenDeparts() {
        assertTrue(rule.allowsDeparture(NO_QUOTA, rulesWithQuota(NO_QUOTA)));
    }

    private EntryRules rulesWithQuota(int entryQuota) {
        return new EntryRules(entryQuota, A_CROSSING_FEE);
    }
}
