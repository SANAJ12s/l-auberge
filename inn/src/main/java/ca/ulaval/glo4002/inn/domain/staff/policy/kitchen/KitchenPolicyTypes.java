package ca.ulaval.glo4002.inn.domain.staff.policy.kitchen;

import ca.ulaval.glo4002.inn.domain.staff.dispatch.PantryStatus;

public enum KitchenPolicyTypes {

    FRESHNESS_FIRST,
    SERVICE_FIRST;

    public static KitchenPolicyTypes forStatus(PantryStatus pantryStatus) {
        return pantryStatus.halfOrMoreExpires() ? FRESHNESS_FIRST : SERVICE_FIRST;
    }
}
