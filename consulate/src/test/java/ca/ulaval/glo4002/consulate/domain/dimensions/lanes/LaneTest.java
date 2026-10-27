package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LaneTest {

    private static final LaneEntryType A_LANE_ENTRY_TYPE = LaneEntryType.PORTAL;
    private static final int AN_AMOUNT = 100;
    private final EntryRules someRules = new EntryRules(300, BigDecimal.valueOf(1000));

    private Lane lane;

    @BeforeEach
    void setUp() {
        lane = new Lane(A_LANE_ENTRY_TYPE, someRules);
    }

    @Test
    void whenCloseLane_thenLaneStatusSetToClosed() {
        lane.closeLane();

        assertEquals(LaneStatus.CLOSED, lane.getLaneStatus());
    }

    @Test
    void whenCloseLane_thenSetsQuotaToNull() {
        lane.closeLane();

        assertNull(lane.getEntryRules().getEntryQuota());
    }

    @Test
    void whenCloseLane_thenSetsCrossingFeeToNull() {
        lane.closeLane();

        assertNull(lane.getEntryRules().getCrossingFee());
    }

    @Test
    void givenNonConvoyLane_whenCalculateDepartureThreshold_thenSetsItNull() {
        Lane nonConvoyLane = new Lane(LaneEntryType.PORTAL, someRules);

        assertNull(nonConvoyLane.getDepartureThreshold());
    }

    @Test
    void givenConvoyLane_whenCalculateArrivalThreshold_thenSetsToHalfQuotaRoundedUp() {
        Lane convoyLane = new Lane(LaneEntryType.CONVOY, someRules);

        int expectedThreshold = someRules.getEntryQuota() / 2;

        assertEquals(expectedThreshold, convoyLane.getDepartureThreshold());
    }

    @Test
    void whenAddWaitingTraveller_thenIncrementsValueOfTravellers() {
        lane.setWaitingTravellers(AN_AMOUNT);

        lane.addWaitingTraveller();

        assertEquals(AN_AMOUNT + 1, lane.getWaitingTravellers());
    }

    @Test
    void givenClosedLane_whenCheckingIfOpen_thenFalse() {
        lane.closeLane();

        boolean result = lane.isOpen();

        assertFalse(result);
    }

    @Test
    void givenOpenLane_whenCheckingIfOpen_thenTrue() {
        lane.setLaneStatus(LaneStatus.SERVED);

        boolean result = lane.isOpen();

        assertTrue(result);
    }
}
