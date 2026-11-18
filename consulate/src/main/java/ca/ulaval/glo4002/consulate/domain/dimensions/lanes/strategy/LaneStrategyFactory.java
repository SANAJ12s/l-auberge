package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.strategy;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public class LaneStrategyFactory {

    public LaneStrategy createLaneStrategy(LaneEntryType laneEntryType) {
        return switch (laneEntryType) {
            case PORTAL -> new PortalLaneStrategy();
            case CURRENT -> new CurrentLaneStrategy();
            case CONVOY -> new ConvoyLaneStrategy();
        };
    }
}
