package ca.ulaval.glo4002.consulate.domain.dimensions.lanes.departure;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.EntryRules;

public class HalfQuotaDepartureRule implements DepartureRule {

    @Override
    public Integer calculateThreshold(EntryRules entryRules) {
        int entryQuota = entryRules.entryQuota();
        int halfQuota = entryQuota / 2;
        if (entryQuota % 2 != 0) {
            halfQuota++;
        }

        return halfQuota;
    }

    @Override
    public boolean allowsDeparture(int quotaUsed, EntryRules entryRules) {
        return quotaUsed >= calculateThreshold(entryRules);
    }
}
