package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LaneTest {

    private static final LaneEntryType A_LANE_ENTRY_TYPE = LaneEntryType.PORTAL;
    private static final EntryRules SOME_RULES = new EntryRules(300, BigDecimal.valueOf(1000));

    private Lane lane;

    @BeforeEach
    void setUp() {
        lane = new Lane(A_LANE_ENTRY_TYPE, SOME_RULES);
    }

    @Test
    void whenCloseLane_thenLaneStatusSetToClosed() {
        lane.closeLane();

        assertEquals(LaneStatus.CLOSED, lane.getLaneStatus());
    }
}
