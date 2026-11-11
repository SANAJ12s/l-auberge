package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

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

        assertEquals(A_QUOTA, effectiveRules.entryQuota());
        assertEquals(new Piece(new BigDecimal(A_FEE)), effectiveRules.crossingFee());
    }

    @Test
    void givenMultipleSubmissions_whenApplying_thenLastSubmissionWins() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(ANOTHER_QUOTA, ANOTHER_FEE));

        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules = getPortalRules(A_DIMENSION);

        assertEquals(ANOTHER_QUOTA, effectiveRules.entryQuota());
        assertEquals(new Piece(new BigDecimal(ANOTHER_FEE)), effectiveRules.crossingFee());
    }

    @Test
    void givenEffectiveRules_whenSubmittingNewRules_thenOldRulesRemainEffective() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(A_DIMENSION, createRules(ANOTHER_QUOTA, ANOTHER_FEE));

        EntryRules effectiveRules = getPortalRules(A_DIMENSION);

        assertEquals(A_QUOTA, effectiveRules.entryQuota());
        assertEquals(new Piece(new BigDecimal(A_FEE)), effectiveRules.crossingFee());
    }

    @Test
    void givenNewRules_whenApplying_thenPreviousRulesAreReplaced() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(A_DIMENSION, createRules(ANOTHER_QUOTA, ANOTHER_FEE));
        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules = getPortalRules(A_DIMENSION);

        assertEquals(ANOTHER_QUOTA, effectiveRules.entryQuota());
        assertEquals(new Piece(new BigDecimal(ANOTHER_FEE)), effectiveRules.crossingFee());
    }

    @Test
    void givenDifferentDimensions_whenApplying_thenEachKeepsItsOwnRules() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.submitRules(ANOTHER_DIMENSION, createRules(ANOTHER_QUOTA, ANOTHER_FEE));

        dimensionEntryRules.applyPendingRules();

        assertEquals(A_QUOTA, getPortalRules(A_DIMENSION).entryQuota());
        assertEquals(ANOTHER_QUOTA, getPortalRules(ANOTHER_DIMENSION).entryQuota());
    }

    @Test
    void whenApplyingRulesForAnotherDimension_thenFirstDimensionRemainsUnchanged() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(ANOTHER_DIMENSION, createRules(ANOTHER_QUOTA, ANOTHER_FEE));
        dimensionEntryRules.applyPendingRules();

        assertEquals(A_QUOTA, getPortalRules(A_DIMENSION).entryQuota());
        assertEquals(ANOTHER_QUOTA, getPortalRules(ANOTHER_DIMENSION).entryQuota());
    }

    @Test
    void givenEffectiveRules_whenApplyingWithoutNewSubmissions_thenRulesRemainUnchanged() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.applyPendingRules();

        assertEquals(A_QUOTA, getPortalRules(A_DIMENSION).entryQuota());
    }

    @Test
    void givenEffectiveRules_whenGettingEffectiveRules_thenReturnsMapContainingRules() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        EntryRules returnedRules = laneOf(dimensionEntryRules.getEffectiveRules().get(A_DIMENSION),
                LaneEntryType.PORTAL).getEntryRules();

        assertEquals(A_QUOTA, returnedRules.entryQuota());
        assertEquals(new Piece(new BigDecimal(A_FEE)), returnedRules.crossingFee());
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
        assertEquals(new Piece(new BigDecimal(A_FEE)), effectivePortal.getEntryRules().crossingFee());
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
        Lane submittedPortal = new Lane(LaneEntryType.PORTAL,
                new EntryRules(A_QUOTA, new Piece(new BigDecimal(A_FEE))));
        dimensionEntryRules.submitRules(A_DIMENSION, new Lanes(List.of(submittedPortal)));

        submittedPortal.closeLane();

        Lane pendingPortal = laneOf(dimensionEntryRules.getPendingRules().get(A_DIMENSION), LaneEntryType.PORTAL);
        assertAll(
                () -> assertEquals(LaneStatus.SERVED, pendingPortal.getLaneStatus()),
                () -> assertEquals(A_QUOTA, pendingPortal.getEntryRules().entryQuota()),
                () -> assertEquals(new Piece(new BigDecimal(A_FEE)), pendingPortal.getEntryRules().crossingFee()));
    }

    @Test
    void givenInvalidDimension_whenSubmittingRules_thenRejectsThemWithoutPendingRules() {
        assertThrows(IllegalArgumentException.class,
                () -> dimensionEntryRules.submitRules(HomeDimension.INVALID, createRules(A_QUOTA, A_FEE)));

        assertTrue(dimensionEntryRules.getPendingRules().isEmpty());
    }

    @Test
    void givenACopy_whenApplyingRulesSubmittedToTheCopy_thenTheOriginalRulesAreUnchanged() {
        DimensionEntryRules copy = dimensionEntryRules.copy();

        copy.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        copy.applyPendingRules();

        assertEquals(LaneStatus.CLOSED, laneOf(dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION),
                LaneEntryType.PORTAL).getLaneStatus());
    }

    @Test
    void whenGettingEffectiveRules_thenDimensionsAreInDeclarationOrder() {
        List<HomeDimension> dimensions = List.copyOf(dimensionEntryRules.getEffectiveRules().keySet());

        assertEquals(List.of(HomeDimension.SALARIA, HomeDimension.BOUCANIA, HomeDimension.HYLEE, HomeDimension.NIMBE,
                HomeDimension.NOCTAMBULIE, HomeDimension.TESSELLE), dimensions);
    }

    @Test
    void whenGettingEffectiveRules_thenReturnedMapCannotBeModified() {
        Map<HomeDimension, Lanes> effectiveRules = dimensionEntryRules.getEffectiveRules();

        assertThrows(UnsupportedOperationException.class, () -> effectiveRules.remove(A_DIMENSION));
    }

    @Test
    void givenEffectiveRules_whenClosingALaneFoundByDimension_thenTheEffectiveLaneStaysOpen() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(A_QUOTA, A_FEE));
        dimensionEntryRules.applyPendingRules();

        laneOf(dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION), LaneEntryType.PORTAL).closeLane();

        assertEquals(LaneStatus.SERVED,
                laneOf(dimensionEntryRules.getEffectiveRules().get(A_DIMENSION), LaneEntryType.PORTAL).getLaneStatus());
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
