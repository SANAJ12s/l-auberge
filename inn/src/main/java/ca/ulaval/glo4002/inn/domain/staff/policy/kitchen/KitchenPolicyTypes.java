package ca.ulaval.glo4002.inn.domain.staff.policy.kitchen;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

public enum KitchenPolicyTypes {

    FRESHNESS_FIRST,
    SERVICE_FIRST;

    public static KitchenPolicyTypes forNight(Pantry pantry, int night) {
        return pantry.halfOrMoreExpires(night) ? FRESHNESS_FIRST : SERVICE_FIRST;
    }
}
