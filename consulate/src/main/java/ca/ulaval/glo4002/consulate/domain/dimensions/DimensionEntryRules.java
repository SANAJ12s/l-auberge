
package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneEntryType;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;

public class DimensionEntryRules {

    private final Map<HomeDimension, Lanes> pendingRules = new EnumMap<>(HomeDimension.class);

    private final Map<HomeDimension, Lanes> effectiveRules = new EnumMap<>(HomeDimension.class);

    public DimensionEntryRules() {
        setupDefaultEffectiveRules();
    }

    private void setupDefaultEffectiveRules() {
        for (HomeDimension dimension : HomeDimension.values()) {
            if (dimension != HomeDimension.INVALID) {
                effectiveRules.put(dimension, new Lanes());
            }
        }
    }

    public void submitRules(HomeDimension dimension, Lanes lanes) {
        pendingRules.put(dimension, lanes);
    }

    public Map<HomeDimension, Lanes> getEffectiveRules() {
        return Map.copyOf(effectiveRules);
    }

    public Lanes findEffectiveRulesByDimension(HomeDimension dimension) {
        return effectiveRules.get(dimension);
    }

    public void applyPendingRules() {
        pendingRules.forEach((dimension, lanes) ->
                        effectiveRules.get(dimension).updateLaneRules(new ArrayList<>(lanes.values())));

        pendingRules.clear();
    }

    public void setTravellerAmountToCorrespondingLane(
            HomeDimension dimension, LaneEntryType laneEntryType, int amount) {
        findEffectiveRulesByDimension(dimension)
                .setWaitingTravellerToLaneOfEntryType(laneEntryType, amount);
    }
}
