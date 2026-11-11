
package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.Piece;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStatus;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;

import static org.junit.jupiter.api.Assertions.*;

class DimensionEntryRulesTest {

    private static final HomeDimension A_DIMENSION = HomeDimension.SALARIA;
    private static final HomeDimension ANOTHER_DIMENSION = HomeDimension.NIMBE;

    private static final int AN_AMOUNT = 67;
    private static final int A_QUOTA = 4;
    private static final int ANOTHER_QUOTA = 6;
    private static final String A_FEE = "500.00";
    private static final String ANOTHER_FEE = "600.00";

    private DimensionEntryRules dimensionEntryRules;

    @BeforeEach
    void setUp() {
        dimensionEntryRules = new DimensionEntryRules();
    }

    @Test
    void givenNoSubmissions_whenApplyingPendingRules_thenDefaultRulesStayClosed() {
        dimensionEntryRules.applyPendingRules();

        Lanes effectiveRules = dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION);

        assertNotNull(effectiveRules);
        assertTrue(effectiveRules.getLanes()
                .stream()
                .allMatch(lane -> lane.getLaneStatus() == LaneStatus.CLOSED));
    }

    @Test
    void givenSubmittedRules_whenGettingEffectiveRulesBeforeApplying_thenDefaultRulesRemainClosed() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));

        Lanes effectiveRules = dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION);

        assertTrue(effectiveRules.getLanes()
                .stream()
                .allMatch(lane -> lane.getLaneStatus() == LaneStatus.CLOSED));
    }

    @Test
    void givenPendingRules_whenApplyingThem_thenRulesBecomeEffective() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));

        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules = getPortalRules(A_DIMENSION);

        assertEquals(A_QUOTA, effectiveRules.getEntryQuota());
        assertEquals(new Piece(new BigDecimal(A_FEE)), effectiveRules.getCrossingFee());
    }

    @Test
    void givenMultipleSubmissions_whenApplying_thenLastSubmissionWins() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(ANOTHER_QUOTA, ANOTHER_FEE));

        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules = getPortalRules(A_DIMENSION);

        assertEquals(ANOTHER_QUOTA, effectiveRules.getEntryQuota());
        assertEquals(new Piece(new BigDecimal(ANOTHER_FEE)), effectiveRules.getCrossingFee());
    }

    @Test
    void givenEffectiveRules_whenSubmittingNewRules_thenOldRulesRemainEffective() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(A_DIMENSION, createRules(ANOTHER_QUOTA, ANOTHER_FEE));

        EntryRules effectiveRules = getPortalRules(A_DIMENSION);

        assertEquals(A_QUOTA, effectiveRules.getEntryQuota());
        assertEquals(new Piece(new BigDecimal(A_FEE)), effectiveRules.getCrossingFee());
    }

    @Test
    void givenNewRules_whenApplying_thenPreviousRulesAreReplaced() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(A_DIMENSION, createRules(ANOTHER_QUOTA, ANOTHER_FEE));
        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules = getPortalRules(A_DIMENSION);

        assertEquals(ANOTHER_QUOTA, effectiveRules.getEntryQuota());
        assertEquals(new Piece(new BigDecimal(ANOTHER_FEE)), effectiveRules.getCrossingFee());
    }

    @Test
    void givenDifferentDimensions_whenApplying_thenEachKeepsItsOwnRules() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.submitRules(ANOTHER_DIMENSION, createRules(ANOTHER_QUOTA, ANOTHER_FEE));

        dimensionEntryRules.applyPendingRules();

        assertEquals(A_QUOTA, getPortalRules(A_DIMENSION).getEntryQuota());
        assertEquals(ANOTHER_QUOTA, getPortalRules(ANOTHER_DIMENSION).getEntryQuota());
    }

    @Test
    void whenApplyingRulesForAnotherDimension_thenFirstDimensionRemainsUnchanged() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(ANOTHER_DIMENSION, createRules(ANOTHER_QUOTA, ANOTHER_FEE));
        dimensionEntryRules.applyPendingRules();

        assertEquals(A_QUOTA, getPortalRules(A_DIMENSION).getEntryQuota());
        assertEquals(ANOTHER_QUOTA, getPortalRules(ANOTHER_DIMENSION).getEntryQuota());
    }

    @Test
    void givenEffectiveRules_whenApplyingWithoutNewSubmissions_thenRulesRemainUnchanged() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.applyPendingRules();

        assertEquals(A_QUOTA, getPortalRules(A_DIMENSION).getEntryQuota());
    }

    @Test
    void givenEffectiveRules_whenGettingEffectiveRules_thenReturnsMapContainingRules() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        EntryRules returnedRules = laneOf(dimensionEntryRules.getEffectiveRules().get(A_DIMENSION),
                LaneEntryType.PORTAL).getEntryRules();

        assertEquals(A_QUOTA, returnedRules.getEntryQuota());
        assertEquals(new Piece(new BigDecimal(A_FEE)), returnedRules.getCrossingFee());
    }

    @Test
    void givenEffectiveRules_whenModifyingReturnedRules_thenEffectiveRulesAreUnchanged() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.getEffectiveRules()
                .get(A_DIMENSION)
                .updateLaneRules(List.of(
                        new Lane(LaneEntryType.CONVOY,
                                new EntryRules(ANOTHER_QUOTA, new Piece(new BigDecimal(ANOTHER_FEE))))));

        Lane effectivePortal = laneOf(dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION),
                LaneEntryType.PORTAL);
        assertEquals(LaneStatus.SERVED, effectivePortal.getLaneStatus());
        assertEquals(new Piece(new BigDecimal(A_FEE)), effectivePortal.getEntryRules().getCrossingFee());
    }

    @Test
    void givenPendingRules_whenModifyingReturnedPendingRules_thenPendingRulesAreUnchanged() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));

        laneOf(dimensionEntryRules.getPendingRules().get(A_DIMENSION), LaneEntryType.PORTAL).closeLane();
        dimensionEntryRules.applyPendingRules();

        assertEquals(LaneStatus.SERVED,
                laneOf(dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION), LaneEntryType.PORTAL)
                        .getLaneStatus());
    }

    @Test
    void givenSubmittedRules_whenModifyingOriginalObject_thenPendingRulesAreUnchanged() {
        Lanes submittedRules = createRules(A_QUOTA, A_FEE);
        dimensionEntryRules.submitRules(A_DIMENSION, submittedRules);

        laneOf(submittedRules, LaneEntryType.PORTAL).closeLane();

        Lane pendingPortal = laneOf(dimensionEntryRules.getPendingRules().get(A_DIMENSION), LaneEntryType.PORTAL);
        assertAll(
                () -> assertEquals(LaneStatus.SERVED, pendingPortal.getLaneStatus()),
                () -> assertEquals(A_QUOTA, pendingPortal.getEntryRules().getEntryQuota()),
                () -> assertEquals(new Piece(new BigDecimal(A_FEE)), pendingPortal.getEntryRules().getCrossingFee()));
    }

    @Test
    void givenInvalidDimension_whenSubmittingRules_thenRejectsThemWithoutPendingRules() {
        assertThrows(IllegalArgumentException.class,
                () -> dimensionEntryRules.submitRules(HomeDimension.INVALID, createRules(A_QUOTA, A_FEE)));

        assertTrue(dimensionEntryRules.getPendingRules().isEmpty());
    }

    @Test
    void whenSetAmountOfTravellers_thenUpdatesCorrectLane() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.setTravellerAmountToCorrespondingLane(
                A_DIMENSION, LaneEntryType.PORTAL, AN_AMOUNT);

        assertEquals(AN_AMOUNT, laneOf(dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION),
                LaneEntryType.PORTAL).getWaitingTravellers());
    }

    private EntryRules getPortalRules(HomeDimension dimension) {
        return laneOf(dimensionEntryRules.findEffectiveRulesByDimension(dimension), LaneEntryType.PORTAL)
                .getEntryRules();
    }

    private static Lanes createRules(int quota, String fee) {
        EntryRules entryRules = new EntryRules(quota, new Piece(new BigDecimal(fee)));
        Lane lane = new Lane(LaneEntryType.PORTAL, entryRules);

        return new Lanes(List.of(lane));
    }

    private static Lane laneOf(Lanes lanes, LaneEntryType laneEntryType) {
        return lanes.getLanes()
                .stream()
                .filter(lane -> lane.getLaneEntryType() == laneEntryType)
                .findFirst()
                .orElseThrow();
    }
}
