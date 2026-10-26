package ca.ulaval.glo4002.consulate.application.dimensions;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import jakarta.inject.Inject;

public class DimensionEntryRulesService {

    private final DimensionEntryRules dimensionEntryRules;

    @Inject
    public DimensionEntryRulesService(
            DimensionEntryRules dimensionEntryRules) {
        this.dimensionEntryRules = dimensionEntryRules;
    }

    public void submitRules(Dimension dimension, Lanes lanes) {
        dimensionEntryRules.submitRules(dimension, lanes);
    }

    public Lanes getEffectiveRules(Dimension dimension) {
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
