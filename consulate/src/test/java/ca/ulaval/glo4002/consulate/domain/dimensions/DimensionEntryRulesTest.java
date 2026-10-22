package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DimensionEntryRulesTest {

    private static final Dimension SALARIA = Dimension.SALARIA;
    private static final Dimension NIMBE = Dimension.NIMBE;

    private DimensionEntryRules dimensionEntryRules;

    @BeforeEach
    void setUp() {
        dimensionEntryRules = new DimensionEntryRules();
    }

    @Test
    void givenNoRulesWhenGettingEffectiveRulesThenThrowsNoEntryRules() {
        NoEntryRulesException exception = assertThrows(
                NoEntryRulesException.class,
                () -> dimensionEntryRules.getEffectiveRules(SALARIA));

        assertEquals("dimension SALARIA has no entry rules in effect", exception.getMessage());
    }

    @Test
    void givenNoRulesWhenFindingEffectiveRulesThenReturnsEmpty() {
        assertTrue(dimensionEntryRules.findEffectiveRules(SALARIA).isEmpty());
    }

    @Test
    void givenNoSubmissionsWhenApplyingPendingRulesThenNoRulesBecomeEffective() {
        assertDoesNotThrow(() -> dimensionEntryRules.applyPendingRules());

        assertTrue(dimensionEntryRules.findEffectiveRules(SALARIA).isEmpty());
    }

    @Test
    void givenSubmittedRulesWhenGettingEffectiveRulesBeforeHearingThenThrowsNoEntryRules() {
        dimensionEntryRules.submitRules(SALARIA, createRules(4, "500.00"));

        assertThrows(
                NoEntryRulesException.class,
                () -> dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    @Test
    void givenPendingRulesWhenApplyingThemThenRulesBecomeEffective() {
        EntryRules rules = createRules(4, "500.00");
        dimensionEntryRules.submitRules(SALARIA, rules);

        dimensionEntryRules.applyPendingRules();

        assertSame(rules, dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    @Test
    void givenMultipleSubmissionsWhenApplyingThenLastSubmissionWins() {
        EntryRules firstRules = createRules(4, "500.00");
        EntryRules lastRules = createRules(6, "300.00");

        dimensionEntryRules.submitRules(SALARIA, firstRules);
        dimensionEntryRules.submitRules(SALARIA, lastRules);

        dimensionEntryRules.applyPendingRules();

        assertSame(lastRules, dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    @Test
    void givenEffectiveRulesWhenSubmittingNewRulesThenOldRulesRemainEffective() {
        EntryRules initialRules = createRules(4, "500.00");
        EntryRules newRules = createRules(6, "300.00");

        dimensionEntryRules.submitRules(SALARIA, initialRules);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(SALARIA, newRules);

        assertSame(initialRules, dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    @Test
    void givenNewRulesWhenApplyingThenPreviousRulesAreCompletelyReplaced() {
        dimensionEntryRules.submitRules(SALARIA, createRules(4, "500.00"));
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(SALARIA, createRules(6, "300.00"));
        dimensionEntryRules.applyPendingRules();

        EntryRules effectiveRules = dimensionEntryRules.getEffectiveRules(SALARIA);

        assertEquals(6, effectiveRules.getEntryQuota());
        assertEquals(new BigDecimal("300.00"), effectiveRules.getCrossingFee());
    }

    @Test
    void givenDifferentDimensionsWhenApplyingThenEachKeepsItsOwnRules() {
        EntryRules salariaRules = createRules(4, "500.00");
        EntryRules nimbeRules = createRules(2, "100.00");

        dimensionEntryRules.submitRules(SALARIA, salariaRules);
        dimensionEntryRules.submitRules(NIMBE, nimbeRules);

        dimensionEntryRules.applyPendingRules();

        assertAll(
                () -> assertSame(salariaRules, dimensionEntryRules.getEffectiveRules(SALARIA)),
                () -> assertSame(nimbeRules, dimensionEntryRules.getEffectiveRules(NIMBE)));
    }

    @Test
    void givenEffectiveRulesWhenApplyingNewRulesForAnotherDimensionThenOtherDimensionRulesRemainUnchanged() {
        EntryRules salariaRules = createRules(4, "500.00");
        dimensionEntryRules.submitRules(SALARIA, salariaRules);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.submitRules(NIMBE, createRules(2, "100.00"));
        dimensionEntryRules.applyPendingRules();

        assertSame(salariaRules, dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    @Test
    void givenEffectiveRulesWhenApplyingWithoutNewSubmissionsThenRulesRemainUnchanged() {
        EntryRules rules = createRules(4, "500.00");

        dimensionEntryRules.submitRules(SALARIA, rules);
        dimensionEntryRules.applyPendingRules();

        dimensionEntryRules.applyPendingRules();

        assertSame(rules, dimensionEntryRules.getEffectiveRules(SALARIA));
    }

    private EntryRules createRules(int quota, String fee) {
        return new EntryRules(quota, new BigDecimal(fee));
    }

    //givenSubmittedRules_WhenGettingBeforeHearing…, givenMultipleSubmissions… et givenEffectiveRules_WhenSubmittingNewRules…. Ils testent la logique du domaine, qu’un mock ne peut pas simuler. Mettre ici.
    /*@Test
    void givenEffectiveRules_WhenSubmittingNewRules_ThenOldRulesAreReturned() {
        resource.submitRules(SALARIA, createRequest(QUOTA, FEE));

        resource.submitRules(SALARIA, createRequest(6, "300.00"));

        Response response = resource.getEffectiveRules(SALARIA);
        EntryRulesResponse result = (EntryRulesResponse) response.getEntity();

        assertAll(
                () -> assertEquals(4, result.getEntryQuota()),
                () -> assertEquals(
                        new BigDecimal(FEE),
                        result.getCrossingFee()));

     */
    /*  @Test
    void givenSubmittedRules_WhenGettingBeforeHearing_ThenRespondsNotFound() {
        resource.submitRules(SALARIA, createRequest(QUOTA, FEE));

        Response response = getEffectiveRulesThroughErrorMapping(SALARIA);

        assertEquals(404, response.getStatus());
        */
    /*@Test
    void givenMultipleSubmissions_WhenApplying_ThenLastSubmissionIsReturned() {
        resource.submitRules(SALARIA, createRequest(QUOTA, FEE));
        resource.submitRules(SALARIA, createRequest(6, "300.00"));

        Response response = resource.getEffectiveRules(SALARIA);
        EntryRulesResponse result = (EntryRulesResponse) response.getEntity();

        assertAll(
                () -> assertEquals(6, result.getEntryQuota()),
                () -> assertEquals(
                        new BigDecimal("300.00"),
                        result.getCrossingFee()));
    }*/

}
