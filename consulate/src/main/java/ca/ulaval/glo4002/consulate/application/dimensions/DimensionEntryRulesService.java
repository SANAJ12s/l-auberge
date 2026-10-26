package ca.ulaval.glo4002.consulate.application.dimensions;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;

public class DimensionEntryRulesService {

    private final DimensionEntryRules dimensionEntryRules;

    public DimensionEntryRulesService(
            DimensionEntryRules dimensionEntryRules) {
        this.dimensionEntryRules = dimensionEntryRules;
    }

    public void submitRules(Dimension dimension, EntryRules rules) {
        dimensionEntryRules.submitRules(dimension, rules);
    }

    public EntryRules getEffectiveRules(Dimension dimension) {
        return dimensionEntryRules.getEffectiveRules(dimension);
    }

    /**
     * Activates the latest pending entry rules for each dimension.
     *
     * Must be called once at the beginning of each hearing, before opening
     * dimension passages. A dimension without rules must not fail the hearing: the
     * hearing should rely on DimensionEntryRules#findEffectiveRules.
     *
     * TODO: Integrate with Execute a hearing when available.
     */


    public void applyPendingRules() {
        dimensionEntryRules.applyPendingRules();
    }
}
