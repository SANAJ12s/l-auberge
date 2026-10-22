package ca.ulaval.glo4002.consulate.domain.dimensions;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

public class DimensionEntryRules {

    private final Map<Dimension, EntryRules> pendingRules = new EnumMap<>(Dimension.class);

    private final Map<Dimension, EntryRules> effectiveRules = new EnumMap<>(Dimension.class);

    public void submitRules(Dimension dimension, EntryRules rules) {
        pendingRules.put(dimension, rules);
    }

    public EntryRules getEffectiveRules(Dimension dimension) {
        return findEffectiveRules(dimension).orElseThrow(() -> new NoEntryRulesException(dimension));
    }

    public Optional<EntryRules> findEffectiveRules(Dimension dimension) {
        return Optional.ofNullable(effectiveRules.get(dimension));
    }

    public void applyPendingRules() {
        effectiveRules.putAll(pendingRules);
        pendingRules.clear();
    }

    public void clearEffectiveRules() {
        effectiveRules.clear();
    }
}
