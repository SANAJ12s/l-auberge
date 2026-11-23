package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;

import static org.junit.jupiter.api.Assertions.*;

class LanesTest {

    private static final LaneEntryType PORTAL = LaneEntryType.PORTAL;
    private static final LaneEntryType CURRENT = LaneEntryType.CURRENT;
    private static final LaneEntryType CONVOY = LaneEntryType.CONVOY;
    private static final LaneEntryType INVALID = LaneEntryType.INVALID;

    private static final int A_QUOTA = 300;
    private static final Piece A_CROSSING_FEE = new Piece(BigDecimal.valueOf(1000));

    private Lane lanePortal;
    private Lane laneCurrent;
    private Lane laneConvoy;

    private Lanes lanes;

    @BeforeEach
    void setUp() {
        lanePortal = new Lane(PORTAL, new EntryRules(A_QUOTA, A_CROSSING_FEE));
        laneCurrent = new Lane(CURRENT, new EntryRules(A_QUOTA, A_CROSSING_FEE));
        laneConvoy = new Lane(CONVOY, new EntryRules(A_QUOTA, A_CROSSING_FEE));

        lanes = new Lanes();
    }

    @Test
    void givenNoLanes_whenInitializing_thenAllLaneEntryTypesPresentInDeclarationOrder() {
        Lanes newLanes = new Lanes();

        assertEquals(List.of(PORTAL, CURRENT, CONVOY, INVALID), laneEntryTypesOf(newLanes));
    }

    @Test
    void givenNoLanes_whenInitializing_thenNoLaneIsOpen() {
        Lanes newLanes = new Lanes();

        assertEquals(List.of(), newLanes.getOpenLanes());
    }

    @Test
    void givenUnorderedLanes_whenCreatingLanes_thenContainsThemInDeclarationOrder() {
        Lanes givenLanes = new Lanes(List.of(laneConvoy, lanePortal, laneCurrent));

        assertEquals(List.of(PORTAL, CURRENT, CONVOY), laneEntryTypesOf(givenLanes));
    }

    @Test
    void givenOpenAndClosedLanes_whenGettingOpenLanes_thenReturnsOnlyOpenLanes() {
        laneCurrent.closeLane();
        Lanes givenLanes = new Lanes(List.of(lanePortal, laneCurrent, laneConvoy));

        assertEquals(List.of(PORTAL, CONVOY), laneEntryTypesOf(givenLanes.getOpenLanes()));
    }

    @Test
    void whenGettingLanes_thenReturnedListCannotBeModified() {
        List<Lane> returnedLanes = lanes.getLanes();

        assertThrows(UnsupportedOperationException.class, () -> returnedLanes.add(lanePortal));
    }

    @Test
    void givenOmittedLanes_whenUpdatingLaneRules_thenClosesUnsetLanes() {
        List<Lane> newLanes = List.of(lanePortal);

        lanes.updateLaneRules(newLanes);

        assertEquals(List.of(PORTAL), laneEntryTypesOf(lanes.getOpenLanes()));
    }

    @Test
    void whenCopyingLanes_thenCopyHasIndependentLanes() {
        Lanes givenLanes = new Lanes(List.of(lanePortal));

        Lanes copy = givenLanes.copy();
        lanePortal.closeLane();

        assertEquals(List.of(PORTAL), laneEntryTypesOf(copy.getOpenLanes()));
    }

    @Test
    void whenClosingALaneReturnedByGetLanes_thenTheLaneOfLanesStaysOpen() {
        Lanes givenLanes = new Lanes(List.of(lanePortal));

        givenLanes.getLanes().getFirst().closeLane();

        assertEquals(List.of(PORTAL), laneEntryTypesOf(givenLanes.getOpenLanes()));
    }

    @Test
    void whenClosingALaneReturnedByGetOpenLanes_thenTheLaneOfLanesStaysOpen() {
        Lanes givenLanes = new Lanes(List.of(lanePortal));

        givenLanes.getOpenLanes().getFirst().closeLane();

        assertEquals(List.of(PORTAL), laneEntryTypesOf(givenLanes.getOpenLanes()));
    }

    private List<LaneEntryType> laneEntryTypesOf(Lanes lanesToRead) {
        return laneEntryTypesOf(lanesToRead.getLanes());
    }

    private List<LaneEntryType> laneEntryTypesOf(List<Lane> lanesToRead) {
        return lanesToRead.stream().map(Lane::getLaneEntryType).toList();
    }
}
