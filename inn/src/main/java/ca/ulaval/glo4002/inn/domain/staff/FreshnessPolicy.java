package ca.ulaval.glo4002.inn.domain.staff;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

public enum FreshnessPolicy {

    FRESHNESS_FIRST {

        @Override
        public List<Dispatch> order(Dispatch freshness, Dispatch cooking) {
            return List.of(freshness, cooking);
        }
    },
    SERVICE_FIRST {

        @Override
        public List<Dispatch> order(Dispatch freshness, Dispatch cooking) {
            return List.of(cooking, freshness);
        }
    };

    public static FreshnessPolicy forNight(Pantry pantry, int night) {
        return pantry.halfOrMoreExpires(night) ? FRESHNESS_FIRST : SERVICE_FIRST;
    }

    public abstract List<Dispatch> order(Dispatch freshness, Dispatch cooking);
}
