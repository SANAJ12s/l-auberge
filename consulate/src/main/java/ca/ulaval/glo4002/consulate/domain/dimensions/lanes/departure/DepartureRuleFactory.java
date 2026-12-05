package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.departure;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;

public class DepartureRuleFactory {

    public DepartureRule createDepartureRule(LaneEntryType laneEntryType) {
        return switch (laneEntryType) {
            case CONVOY -> new HalfQuotaDepartureRule();
            case PORTAL, CURRENT -> new NoDepartureRule();
        };
    }
}
