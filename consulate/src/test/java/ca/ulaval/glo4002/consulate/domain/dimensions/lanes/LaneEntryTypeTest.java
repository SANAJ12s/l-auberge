package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LaneEntryTypeTest {

    @Test
    void givenLaneNameInAnyCase_whenConvertingFromString_thenReturnsLaneEntryType() {
        assertEquals(LaneEntryType.CONVOY, LaneEntryType.fromString("convoy"));
    }

    @Test
    void givenUnknownLaneName_whenConvertingFromString_thenReturnsNull() {
        assertNull(LaneEntryType.fromString("unknown"));
    }
}
