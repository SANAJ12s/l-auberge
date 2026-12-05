package ca.ulaval.glo4002.consulate.domain.dimensions.lanes;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;
import ca.ulaval.glo4002.consulate.domain.species.Menhir;
import ca.ulaval.glo4002.consulate.domain.species.Merfolk;
import ca.ulaval.glo4002.consulate.domain.species.Quidam;
import ca.ulaval.glo4002.consulate.domain.species.Species;

import static org.junit.jupiter.api.Assertions.*;

class LaneTest {

    private static final LaneEntryType A_LANE_ENTRY_TYPE = LaneEntryType.PORTAL;
    private static final HomeDimension A_DIMENSION = HomeDimension.SALARIA;
    private static final HomeDimension ANOTHER_DIMENSION = HomeDimension.HYLEE;
    private static final int A_QUOTA = 300;
    private static final int ITS_DEPARTURE_THRESHOLD = 150;
    private static final int ANOTHER_QUOTA = 8;
    private static final Piece A_CROSSING_FEE = new Piece(BigDecimal.valueOf(1000));
    private static final EntryRules SOME_RULES = new EntryRules(A_QUOTA, A_CROSSING_FEE);
    private static final EntryRules OTHER_RULES = new EntryRules(ANOTHER_QUOTA, A_CROSSING_FEE);
    private static final Species A_SPECIES = new Menhir();
    private static final int A_MASS_KG = 75;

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

    @Test
    void whenCloseLane_thenSetsQuotaToNull() {
        lane.closeLane();

        assertNull(lane.getEntryRules().entryQuota());
    }

    @Test
    void whenCloseLane_thenSetsCrossingFeeToNull() {
        lane.closeLane();

        assertNull(lane.getEntryRules().crossingFee());
    }

    @Test
    void whenCloseLane_thenGivenRulesAreUnchanged() {
        lane.closeLane();

        assertEquals(new EntryRules(A_QUOTA, A_CROSSING_FEE), SOME_RULES);
    }

    @Test
    void givenClosedLane_whenUpdatingRules_thenLaneIsOpen() {
        lane.closeLane();

        lane.updateRules(OTHER_RULES);

        assertTrue(lane.isOpen());
    }

    @Test
    void givenClosedLane_whenUpdatingRules_thenLaneHasTheNewRules() {
        lane.closeLane();

        lane.updateRules(OTHER_RULES);

        assertEquals(OTHER_RULES, lane.getEntryRules());
    }

    @Test
    void givenConvoyLane_whenCloseLane_thenDepartureThresholdIsNull() {
        Lane convoyLane = new Lane(LaneEntryType.CONVOY, SOME_RULES);

        convoyLane.closeLane();

        assertNull(convoyLane.getDepartureThreshold());
    }

    @Test
    void givenOpenConvoyLane_whenGettingDepartureThreshold_thenIsCalculatedFromItsQuota() {
        Lane convoyLane = new Lane(LaneEntryType.CONVOY, SOME_RULES);

        assertEquals(ITS_DEPARTURE_THRESHOLD, convoyLane.getDepartureThreshold());
    }

    @Test
    void givenNonConvoyLane_whenGettingDepartureThreshold_thenIsNull() {
        Lane nonConvoyLane = new Lane(LaneEntryType.PORTAL, SOME_RULES);

        assertNull(nonConvoyLane.getDepartureThreshold());
    }

    @Test
    void givenConvoyLaneBelowItsDepartureThreshold_whenCheckingDeparture_thenDoesNotDepart() {
        Lane convoyLane = new Lane(LaneEntryType.CONVOY, SOME_RULES);

        assertFalse(convoyLane.allowsDeparture(ITS_DEPARTURE_THRESHOLD - 1));
    }

    @Test
    void givenConvoyLaneReachingItsDepartureThreshold_whenCheckingDeparture_thenDeparts() {
        Lane convoyLane = new Lane(LaneEntryType.CONVOY, SOME_RULES);

        assertTrue(convoyLane.allowsDeparture(ITS_DEPARTURE_THRESHOLD));
    }

    @Test
    void givenNonConvoyLane_whenCheckingDeparture_thenAlwaysDeparts() {
        Lane nonConvoyLane = new Lane(LaneEntryType.PORTAL, SOME_RULES);

        assertTrue(nonConvoyLane.allowsDeparture(0));
    }

    @Test
    void whenCopyingLane_thenCopyHasSameStateButIsIndependent() {
        Lane convoyLane = new Lane(LaneEntryType.CONVOY, SOME_RULES);
        convoyLane.updateWaitingTravellers(A_DIMENSION,
                passageFilesOf(readyFile("EX-01", A_DIMENSION, A_SPECIES)));

        Lane copy = convoyLane.copy();
        convoyLane.closeLane();

        assertAll(
                () -> assertEquals(LaneEntryType.CONVOY, copy.getLaneEntryType()),
                () -> assertEquals(LaneStatus.SERVED, copy.getLaneStatus()),
                () -> assertEquals(SOME_RULES, copy.getEntryRules()),
                () -> assertEquals(1, copy.getWaitingTravellers()),
                () -> assertEquals(ITS_DEPARTURE_THRESHOLD, copy.getDepartureThreshold()));
    }

    @Test
    void givenClosedLane_whenCheckingIfOpen_thenFalse() {
        lane.closeLane();

        boolean result = lane.isOpen();

        assertFalse(result);
    }

    @Test
    void givenOpenLane_whenCheckingIfOpen_thenTrue() {
        boolean result = lane.isOpen();

        assertTrue(result);
    }

    @Test
    void givenFilesOfSeveralDimensionsAndLanes_whenUpdatingWaitingTravellers_thenCountsOnlyItsOwnReadyFiles() {
        PassageFileArchive passageFileArchive = passageFilesOf(
                readyFile("EX-01", A_DIMENSION, new Quidam()),
                readyFile("EX-02", ANOTHER_DIMENSION, new Quidam()),
                readyFile("EX-03", A_DIMENSION, new Merfolk()));

        lane.updateWaitingTravellers(A_DIMENSION, passageFileArchive);

        assertEquals(1, lane.getWaitingTravellers());
    }

    @Test
    void givenClosedLaneWithAFileToBoardOfItsType_whenUpdatingWaitingTravellers_thenItIsWaiting() {
        Lane closedConvoyLane = new Lane(LaneEntryType.CONVOY, SOME_RULES);
        closedConvoyLane.closeLane();

        closedConvoyLane.updateWaitingTravellers(A_DIMENSION,
                passageFilesOf(readyFile("EX-01", A_DIMENSION, A_SPECIES)));

        assertEquals(1, closedConvoyLane.getWaitingTravellers());
    }

    private PassageFileArchive passageFilesOf(PassageFile... files) {
        return new PassageFileArchive(List.of(files));
    }

    private PassageFile readyFile(String existenceNumber, HomeDimension dimension, Species species) {
        PassageFile file = new PassageFile(existenceNumber, 1, dimension, A_MASS_KG, species, 1);
        file.markReadyToBoard();
        return file;
    }
}
