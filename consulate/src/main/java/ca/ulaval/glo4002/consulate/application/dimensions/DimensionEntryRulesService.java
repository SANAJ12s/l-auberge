package ca.ulaval.glo4002.consulate.application.dimensions;

import java.util.Optional;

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

    public Optional<EntryRules> getEffectiveRules(Dimension dimension) {
        return dimensionEntryRules.getEffectiveRules(dimension);
    }

    public void applyPendingRules() {
        dimensionEntryRules.applyPendingRules();
    }
}