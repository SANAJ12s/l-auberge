package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;

public class DimensionEntryRules {

    private final Map<HomeDimension, Lanes> pendingRules = new EnumMap<>(HomeDimension.class);

    private final Map<HomeDimension, Lanes> effectiveRules = new EnumMap<>(HomeDimension.class);

    public DimensionEntryRules() {
        setupDefaultEffectiveRules();
    }

    public DimensionEntryRules(Map<HomeDimension, Lanes> effectiveRules, Map<HomeDimension, Lanes> pendingRules) {
        setupDefaultEffectiveRules();
        this.effectiveRules.putAll(effectiveRules);
        this.pendingRules.putAll(pendingRules);
    }

    private void setupDefaultEffectiveRules() {
        for (HomeDimension dimension : HomeDimension.values()) {
            if (dimension != HomeDimension.INVALID) {
                effectiveRules.put(dimension, new Lanes());
            }
        }
    }

    public void submitRules(HomeDimension dimension, Lanes lanes) {
        if (dimension == HomeDimension.INVALID) {
            throw new IllegalArgumentException("cannot submit entry rules for an invalid dimension");
        }
        pendingRules.put(dimension, lanes.copy());
    }

    public DimensionEntryRules copy() {
        return new DimensionEntryRules(copyOf(effectiveRules), copyOf(pendingRules));
    }

    public Map<HomeDimension, Lanes> getEffectiveRules() {
        return copyOf(effectiveRules);
    }

    public Map<HomeDimension, Lanes> getPendingRules() {
        return copyOf(pendingRules);
    }

    public Lanes findEffectiveRulesByDimension(HomeDimension dimension) {
        Lanes lanes = effectiveRules.get(dimension);
        return lanes == null ? null : lanes.copy();
    }

    public void applyPendingRules() {
        pendingRules.forEach(
                (dimension, lanes) -> effectiveRules.get(dimension).updateLaneRules(lanes.getLanes()));

        pendingRules.clear();
    }

    public void updateWaitingTravellers(PassageFiles passageFiles) {
        effectiveRules.forEach((dimension, lanes) -> lanes.updateWaitingTravellers(dimension, passageFiles));
    }

    private Map<HomeDimension, Lanes> copyOf(Map<HomeDimension, Lanes> rules) {
        Map<HomeDimension, Lanes> copy = new EnumMap<>(HomeDimension.class);
        rules.forEach((dimension, lanes) -> copy.put(dimension, lanes.copy()));
        return Collections.unmodifiableMap(copy);
    }
}
