package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.departure;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;

public interface DepartureRule {

    Integer calculateThreshold(EntryRules entryRules);

    boolean allowsDeparture(int quotaUsed, EntryRules entryRules);
}
