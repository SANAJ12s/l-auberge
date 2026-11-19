package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.departure;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class DepartureRuleFactoryTest {

    private final DepartureRuleFactory factory = new DepartureRuleFactory();

    @Test
    void givenConvoy_whenCreatingDepartureRule_thenCreatesHalfQuotaRule() {
        assertInstanceOf(HalfQuotaDepartureRule.class, factory.createDepartureRule(LaneEntryType.CONVOY));
    }

    @Test
    void givenPortal_whenCreatingDepartureRule_thenCreatesNoDepartureRule() {
        assertInstanceOf(NoDepartureRule.class, factory.createDepartureRule(LaneEntryType.PORTAL));
    }

    @Test
    void givenCurrent_whenCreatingDepartureRule_thenCreatesNoDepartureRule() {
        assertInstanceOf(NoDepartureRule.class, factory.createDepartureRule(LaneEntryType.CURRENT));
    }
}
