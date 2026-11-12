package ca.ulaval.glo4002.inn.domain.staff.policy.kitchen;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.Dispatch;

public enum KitchenPolicyTypes {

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

    public static KitchenPolicyTypes forNight(Pantry pantry, int night) {
        return pantry.halfOrMoreExpires(night) ? FRESHNESS_FIRST : SERVICE_FIRST;
    }

    public abstract List<Dispatch> order(Dispatch freshness, Dispatch cooking);
}
