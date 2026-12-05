package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;

import static org.junit.jupiter.api.Assertions.*;

class LaneStationTest {

    private static final LaneEntryType PORTAL = LaneEntryType.PORTAL;
    private static final LaneEntryType CURRENT = LaneEntryType.CURRENT;
    private static final LaneEntryType CONVOY = LaneEntryType.CONVOY;

    private static final int A_QUOTA = 300;
    private static final Piece A_CROSSING_FEE = new Piece(BigDecimal.valueOf(1000));

    private Lane lanePortal;
    private Lane laneCurrent;
    private Lane laneConvoy;

    private LaneStation laneStation;

    @BeforeEach
    void setUp() {
        lanePortal = new Lane(PORTAL, new EntryRules(A_QUOTA, A_CROSSING_FEE));
        laneCurrent = new Lane(CURRENT, new EntryRules(A_QUOTA, A_CROSSING_FEE));
        laneConvoy = new Lane(CONVOY, new EntryRules(A_QUOTA, A_CROSSING_FEE));

        laneStation = new LaneStation();
    }

    @Test
    void givenNoLanes_whenInitializing_thenAllLaneEntryTypesPresentInDeclarationOrder() {
        LaneStation newLaneStation = new LaneStation();

        assertEquals(List.of(PORTAL, CURRENT, CONVOY), laneEntryTypesOf(newLaneStation));
    }

    @Test
    void givenNoLanes_whenInitializing_thenNoLaneIsOpen() {
        LaneStation newLaneStation = new LaneStation();

        assertEquals(List.of(), newLaneStation.getOpenLanes());
    }

    @Test
    void givenUnorderedLanes_whenCreatingLanes_thenContainsThemInDeclarationOrder() {
        LaneStation givenLaneStation = new LaneStation(List.of(laneConvoy, lanePortal, laneCurrent));

        assertEquals(List.of(PORTAL, CURRENT, CONVOY), laneEntryTypesOf(givenLaneStation));
    }

    @Test
    void givenOpenAndClosedLanes_whenGettingOpenLanes_thenReturnsOnlyOpenLanes() {
        laneCurrent.closeLane();
        LaneStation givenLaneStation = new LaneStation(List.of(lanePortal, laneCurrent, laneConvoy));

        assertEquals(List.of(PORTAL, CONVOY), laneEntryTypesOf(givenLaneStation.getOpenLanes()));
    }

    @Test
    void whenGettingLanes_thenReturnedListCannotBeModified() {
        List<Lane> returnedLanes = laneStation.getLanes();

        assertThrows(UnsupportedOperationException.class, () -> returnedLanes.add(lanePortal));
    }

    @Test
    void givenOmittedLanes_whenUpdatingLaneRules_thenClosesUnsetLanes() {
        List<Lane> newLanes = List.of(lanePortal);

        laneStation.updateLaneRules(newLanes);

        assertEquals(List.of(PORTAL), laneEntryTypesOf(laneStation.getOpenLanes()));
    }

    @Test
    void whenCopyingLanes_thenCopyHasIndependentLanes() {
        LaneStation givenLaneStation = new LaneStation(List.of(lanePortal));

        LaneStation copy = givenLaneStation.copy();
        lanePortal.closeLane();

        assertEquals(List.of(PORTAL), laneEntryTypesOf(copy.getOpenLanes()));
    }

    @Test
    void whenClosingALaneReturnedByGetLanes_thenTheLaneOfLanesStaysOpen() {
        LaneStation givenLaneStation = new LaneStation(List.of(lanePortal));

        givenLaneStation.getLanes().getFirst().closeLane();

        assertEquals(List.of(PORTAL), laneEntryTypesOf(givenLaneStation.getOpenLanes()));
    }

    @Test
    void whenClosingALaneReturnedByGetOpenLanes_thenTheLaneOfLanesStaysOpen() {
        LaneStation givenLaneStation = new LaneStation(List.of(lanePortal));

        givenLaneStation.getOpenLanes().getFirst().closeLane();

        assertEquals(List.of(PORTAL), laneEntryTypesOf(givenLaneStation.getOpenLanes()));
    }

    private List<LaneEntryType> laneEntryTypesOf(LaneStation laneStationToRead) {
        return laneEntryTypesOf(laneStationToRead.getLanes());
    }

    private List<LaneEntryType> laneEntryTypesOf(List<Lane> lanesToRead) {
        return lanesToRead.stream().map(Lane::getLaneEntryType).toList();
    }
}
