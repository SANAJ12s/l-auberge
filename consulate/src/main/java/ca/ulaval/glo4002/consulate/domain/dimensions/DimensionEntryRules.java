package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;

public class DimensionEntryRules {

    private final Map<Dimension, Lanes> pendingRules = new EnumMap<>(Dimension.class);

    private final Map<Dimension, Lanes> effectiveRules = new EnumMap<>(Dimension.class);

    public void submitRules(Dimension dimension, Lanes lanes) {
        pendingRules.put(dimension, lanes);
    }

    public Lanes getEffectiveRules(Dimension dimension) {
        return findEffectiveRules(dimension).orElseThrow(() -> new NoEntryRulesException(dimension));
    }

    public Optional<Lanes> findEffectiveRules(Dimension dimension) {
        return Optional.ofNullable(effectiveRules.get(dimension));
    }

    public void applyPendingRules() {
        effectiveRules.putAll(pendingRules);
        pendingRules.clear();
    }
}
