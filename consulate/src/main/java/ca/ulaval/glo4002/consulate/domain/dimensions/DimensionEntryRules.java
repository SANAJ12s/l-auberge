package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;

public class DimensionEntryRules {

    private final Map<HomeDimension, LaneStation> pendingRules = new EnumMap<>(HomeDimension.class);

    private final Map<HomeDimension, LaneStation> effectiveRules = new EnumMap<>(HomeDimension.class);

    public DimensionEntryRules() {
        setupDefaultEffectiveRules();
    }

    public DimensionEntryRules(Map<HomeDimension, LaneStation> effectiveRules,
            Map<HomeDimension, LaneStation> pendingRules) {
        setupDefaultEffectiveRules();
        this.effectiveRules.putAll(effectiveRules);
        this.pendingRules.putAll(pendingRules);
    }

    private void setupDefaultEffectiveRules() {
        for (HomeDimension dimension : HomeDimension.values()) {
            effectiveRules.put(dimension, new LaneStation());
        }
    }

    public void submitRules(HomeDimension dimension, LaneStation laneStation) {
        pendingRules.put(dimension, laneStation.copy());
    }

    public DimensionEntryRules copy() {
        return new DimensionEntryRules(copyOf(effectiveRules), copyOf(pendingRules));
    }

    public Map<HomeDimension, LaneStation> getEffectiveRules() {
        return copyOf(effectiveRules);
    }

    public Map<HomeDimension, LaneStation> getPendingRules() {
        return copyOf(pendingRules);
    }

    public LaneStation findEffectiveRulesByDimension(HomeDimension dimension) {
        LaneStation laneStation = effectiveRules.get(dimension);
        return laneStation == null ? null : laneStation.copy();
    }

    public void applyPendingRules() {
        pendingRules.forEach(
                (dimension, lanes) -> effectiveRules.get(dimension).updateLaneRules(lanes.getLanes()));

        pendingRules.clear();
    }

    public void updateWaitingTravellers(PassageFileArchive passageFileArchive) {
        effectiveRules.forEach((dimension, lanes) -> lanes.updateWaitingTravellers(dimension, passageFileArchive));
    }

    private Map<HomeDimension, LaneStation> copyOf(Map<HomeDimension, LaneStation> rules) {
        Map<HomeDimension, LaneStation> copy = new EnumMap<>(HomeDimension.class);
        rules.forEach((dimension, lanes) -> copy.put(dimension, lanes.copy()));
        return Collections.unmodifiableMap(copy);
    }
}
