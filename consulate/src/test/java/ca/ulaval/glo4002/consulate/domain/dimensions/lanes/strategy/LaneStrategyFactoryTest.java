package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class LaneStrategyFactoryTest {

    private final LaneStrategyFactory factory = new LaneStrategyFactory();

    @Test
    void givenPortal_whenCreatingLaneStrategy_thenCreatesPortalStrategy() {
        assertInstanceOf(PortalLaneStrategy.class, factory.createLaneStrategy(LaneEntryType.PORTAL));
    }

    @Test
    void givenCurrent_whenCreatingLaneStrategy_thenCreatesCurrentStrategy() {
        assertInstanceOf(CurrentLaneStrategy.class, factory.createLaneStrategy(LaneEntryType.CURRENT));
    }

    @Test
    void givenConvoy_whenCreatingLaneStrategy_thenCreatesConvoyStrategy() {
        assertInstanceOf(ConvoyLaneStrategy.class, factory.createLaneStrategy(LaneEntryType.CONVOY));
    }
}
