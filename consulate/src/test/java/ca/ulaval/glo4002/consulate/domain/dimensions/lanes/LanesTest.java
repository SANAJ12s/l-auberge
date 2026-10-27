package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Species;

import static org.junit.jupiter.api.Assertions.*;

class LanesTest {

    private static final LaneEntryType PORTAL = LaneEntryType.PORTAL;
    private static final LaneEntryType CURRENT = LaneEntryType.CURRENT;
    private static final LaneEntryType CONVOY = LaneEntryType.CONVOY;
    private static final Species A_SPECIES = Species.PLANTAGENET;

    private static final EntryRules SOME_RULES = new EntryRules(300, BigDecimal.valueOf(1000));

    private Lane lanePortal;
    private Lane laneCurrent;
    private Lane laneConvoy;

    private Lanes lanes;

    @BeforeEach
    void setUp() {
        lanePortal = new Lane(PORTAL, SOME_RULES);
        laneCurrent = new Lane(CURRENT, SOME_RULES);
        laneConvoy = new Lane(CONVOY, SOME_RULES);

        lanes = new Lanes();
    }

    @Test
    void givenNoLanes_whenInitializing_thenAllLaneEntryTypesPresent() {
        Lanes newLanes = new Lanes();

        assertNotNull(newLanes.get(PORTAL));
        assertNotNull(newLanes.get(CURRENT));
        assertNotNull(newLanes.get(CONVOY));
    }

    @Test
    void whenPuttingLanes_thenLanesGetsSetToNewlyGivenLanes() {
        List<Lane> newLanes = List.of(lanePortal, laneCurrent, laneConvoy);

        lanes.putLanes(newLanes);

        assertEquals(lanePortal, lanes.get(PORTAL));
        assertEquals(laneCurrent, lanes.get(CURRENT));
        assertEquals(laneConvoy, lanes.get(CONVOY));
    }

    @Test
    void givenOmittedLanes_whenUpdatingLaneRules_thenClosesUnsetLanes() {
        List<Lane> newLanes = List.of(lanePortal);

        lanes.updateLaneRules(newLanes);

        assertEquals(LaneStatus.CLOSED, lanes.get(CONVOY).getLaneStatus());
    }

    @Test
    void givenClosedAssociatedLane_whenFindValidLaneFor_thenFindsNull() {
        lanes.get(A_SPECIES.getLaneEntryType()).closeLane();

        Lane result = lanes.findValidLaneFor(A_SPECIES);

        assertNull(result);
    }

    @Test
    void givenOpenAssociatedLane_whenFindValidLaneFor_thenFindsLane() {
        lanes.get(A_SPECIES.getLaneEntryType()).setLaneStatus(LaneStatus.SERVED);

        Lane result = lanes.findValidLaneFor(A_SPECIES);

        assertEquals(lanes.get(A_SPECIES.getLaneEntryType()), result);
    }

}
