package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;

import static org.junit.jupiter.api.Assertions.*;

class EntryRulesTest {

    private static final Integer AN_EVEN_ENTRY_QUOTA = 21498760;
    private static final Integer AN_ODD_ENTRY_QUOTA = 21498761;
    private static final Piece ANY_CROSSING_FEE = new Piece(new BigDecimal("1208986.11"));

    @Test
    void givenEvenEntryQuota_whenCalculateThreshold_thenReturnsCorrectValue() {
        EntryRules entryRules = new EntryRules(AN_EVEN_ENTRY_QUOTA, ANY_CROSSING_FEE);
        Integer expectedQuota = AN_EVEN_ENTRY_QUOTA / 2;

        Integer result = entryRules.calculateThreshold();

        assertEquals(expectedQuota, result);
    }

    @Test
    void givenOddEntryQuota_whenCalculateThreshold_thenReturnsCorrectValue() {
        EntryRules entryRules = new EntryRules(AN_ODD_ENTRY_QUOTA, ANY_CROSSING_FEE);
        Integer expectedQuota = (AN_ODD_ENTRY_QUOTA / 2) + 1;

        Integer result = entryRules.calculateThreshold();

        assertEquals(expectedQuota, result);
    }
}
