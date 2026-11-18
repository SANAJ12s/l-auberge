package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.departure;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoDepartureRuleTest {

    private static final EntryRules SOME_RULES = new EntryRules(4, new Piece(new BigDecimal("100.00")));
    private static final int NO_QUOTA_USED = 0;

    private final NoDepartureRule rule = new NoDepartureRule();

    @Test
    void whenCalculatingThreshold_thenHasNone() {
        assertNull(rule.calculateThreshold(SOME_RULES));
    }

    @Test
    void givenNoQuotaUsed_whenCheckingDeparture_thenDeparts() {
        assertTrue(rule.allowsDeparture(NO_QUOTA_USED, SOME_RULES));
    }
}
