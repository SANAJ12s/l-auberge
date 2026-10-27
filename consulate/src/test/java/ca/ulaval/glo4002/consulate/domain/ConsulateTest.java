package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;

import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ConsulateTest {

    private static final Dimension A_DIMENSION = Dimension.SALARIA;
    private static final EntryRules A_RULE = new EntryRules(4, new BigDecimal("500.00"));
    private static final EntryRules AN_OTHER_RULE = new EntryRules(6, new BigDecimal("200.00"));

    private Consulate consulate;

    @BeforeEach
    void setUp() {
        consulate = new Consulate();
    }

    @Test
    void givenNoPastHearing_whenExecutingHearing_thenReturnsFirstHearing() {
        int hearing = consulate.executeHearing();

        assertEquals(1, hearing);
    }

    @Test
    void givenLastHearing_whenExecutingHearing_thenIncrementsHearingNumber() {
        consulate.executeHearing();

        int hearing = consulate.executeHearing();

        assertEquals(2, hearing);
    }

    @Test
    void givenUnProcessedPassageFiles_whenExecuteHearing_thenProcessedInSortedOrder() {

    }

    @Test
    void givenAlreadyEffectiveRules_whenExecuteHearing_thenRulesRemainsTheSame() {
        consulate.submitEntryRules(A_DIMENSION, A_RULE);
        consulate.executeHearing();

        consulate.executeHearing();

        assertSame(A_RULE, consulate.getEffectiveEntryRules(A_DIMENSION));
    }

    @Test
    void givenEffectiveRules_whenSubmitNewRulesAndExecuteHearing_thenLastRulesApplied() {
        consulate.submitEntryRules(A_DIMENSION, A_RULE);
        consulate.executeHearing();
        consulate.submitEntryRules(A_DIMENSION, AN_OTHER_RULE);

        consulate.executeHearing();

        assertSame(AN_OTHER_RULE, consulate.getEffectiveEntryRules(A_DIMENSION));
    }

    @Test
    @Disabled("TODO")
    void givenTravellerToBoard_whenExecutingHearingWithRules_thenPassageFileIsClosed() {

    }

    @Test
    @Disabled("TODO")
    void givenNoRulesForDimension_whenExecutingHearing_thenTravellerIsNotBoarded() {

    }

    @Test
    @Disabled("TODO")
    void givenDiemensionOpeningFeeAndTravellersToBoard_whenExecuteHearing_thenReturnFeeToPayPerTraveller() {

    }


    @Test
    @Disabled("TODO")
    void givenMoreTravellersToBoardThanQuota_whenExecuteHearing_thenOldestFileWithSmallerExistenceNumberBoard() {

    }

}
