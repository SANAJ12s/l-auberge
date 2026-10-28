package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;

import static org.junit.jupiter.api.Assertions.*;

class DimensionEntryRulesTest {

    private static final HomeDimension A_DIMENSION = HomeDimension.SALARIA;
    private static final HomeDimension ANOTHER_DIMENSION = HomeDimension.NIMBE;

    private static final LaneEntryType AN_ENTRY_TYPE = LaneEntryType.CURRENT;
    private static final int AN_AMOUNT = 67;

    private static final Lanes SOME_RULES = createRules(4, "500.00");
    private static final Lanes SOME_OTHER_RULES = createRules(3, "600.00");

    private DimensionEntryRules dimensionEntryRules;

    @BeforeEach
    void setUp() {
        dimensionEntryRules = new DimensionEntryRules();
    }

    @Test
    void givenNoSubmissions_whenApplyingPendingRules_thenDefaultRulesStayEffective() {
        dimensionEntryRules.applyPendingRules();

        Lanes effectiveRules = dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION);

        assertNotNull(effectiveRules);
    }

    @Test
    void givenSubmittedRules_whenGettingEffectiveRulesBeforeApplying_thenReturnsDefaultRules() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);

        assertNotEquals(SOME_RULES, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenPendingRules_whenApplyingThem_thenRulesBecomeEffective() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_RULES, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenMultipleSubmissions_whenApplying_thenLastSubmissionWins() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_OTHER_RULES);

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_OTHER_RULES, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenEffectiveRules_whenSubmittingNewRules_thenOldRulesRemainEffective() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(A_DIMENSION, SOME_OTHER_RULES);

        assertSame(SOME_RULES, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenNewRules_whenApplying_thenPreviousRulesAreCompletelyReplaced() {
        dimensionEntryRules.submitRules(A_DIMENSION, createRules(4, "500.00"));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(A_DIMENSION, createRules(6, "300.00"));
        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules = dimensionEntryRules
                .findEffectiveRulesByDimension(A_DIMENSION)
                .get(LaneEntryType.PORTAL)
                .getEntryRules();

        assertEquals(6, effectiveRules.getEntryQuota());
        assertEquals(new BigDecimal("300.00"), effectiveRules.getCrossingFee());
    }

    @Test
    void givenDifferentDimensions_whenApplying_thenEachKeepsItsOwnRules() {
        Lanes salariaRules = createRules(4, "500.00");
        Lanes nimbeRules = createRules(2, "100.00");

        dimensionEntryRules.submitRules(A_DIMENSION, salariaRules);
        dimensionEntryRules.submitRules(ANOTHER_DIMENSION, nimbeRules);

        dimensionEntryRules.applyPendingRules();

        assertAll(
                () -> assertSame(salariaRules, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION)),
                () -> assertSame(nimbeRules, dimensionEntryRules.findEffectiveRulesByDimension(ANOTHER_DIMENSION)));
    }

    @Test
    void whenApplyingNewRulesForAnotherDimension_thenOtherDimensionRulesRemainUnchanged() {
        Lanes salariaRules = createRules(4, "500.00");

        dimensionEntryRules.submitRules(A_DIMENSION, salariaRules);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(ANOTHER_DIMENSION, createRules(2, "100.00"));
        dimensionEntryRules.applyPendingRules();

        assertSame(salariaRules, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenEffectiveRules_whenApplyingWithoutNewSubmissions_thenRulesRemainUnchanged() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_RULES, dimensionEntryRules.findEffectiveRulesByDimension(A_DIMENSION));
    }

    @Test
    void givenEffectiveRules_whenGettingEffectiveRules_thenReturnsMapContainingRules() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        assertSame(SOME_RULES, dimensionEntryRules.getEffectiveRules().get(A_DIMENSION));
    }

    @Test
    void whenSetAmountOfTravellers_thenFindsTheRightLanesToSetAmountOfTravellers() {
        dimensionEntryRules.submitRules(A_DIMENSION, SOME_RULES);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.setTravellerAmountToCorrespondingLane(A_DIMENSION, AN_ENTRY_TYPE, AN_AMOUNT);

        assertEquals(AN_AMOUNT, dimensionEntryRules
                .findEffectiveRulesByDimension(A_DIMENSION)
                .getByLaneEntryType(AN_ENTRY_TYPE)
                .getWaitingTravellers());
    }

    private static Lanes createRules(int quota, String fee) {
        EntryRules entryRules = new EntryRules(quota, new BigDecimal(fee));
        Lane lane = new Lane(LaneEntryType.PORTAL, entryRules);

        Lanes lanes = new Lanes();
        lanes.putLanes(List.of(lane));

        return lanes;
    }
}
