package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.departure;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;

public class NoDepartureRule implements DepartureRule {

    @Override
    public Integer calculateThreshold(EntryRules entryRules) {
        return null;
    }

    @Override
    public boolean allowsDeparture(int quotaUsed, EntryRules entryRules) {
        return true;
    }
}
