package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LaneEntryTypeTest {

    @Test
    void givenConvoy_whenCheckingDepartureThreshold_thenHasOne() {
        assertTrue(LaneEntryType.CONVOY.hasDepartureThreshold());
    }

    @Test
    void givenPortal_whenCheckingDepartureThreshold_thenHasNone() {
        assertFalse(LaneEntryType.PORTAL.hasDepartureThreshold());
    }

    @Test
    void givenCurrent_whenCheckingDepartureThreshold_thenHasNone() {
        assertFalse(LaneEntryType.CURRENT.hasDepartureThreshold());
    }

    @Test
    void givenLaneNameInAnyCase_whenConvertingFromString_thenReturnsLaneEntryType() {
        assertEquals(LaneEntryType.CONVOY, LaneEntryType.fromString("convoy"));
    }

    @Test
    void givenUnknownLaneName_whenConvertingFromString_thenReturnsNull() {
        assertNull(LaneEntryType.fromString("unknown"));
    }
}
