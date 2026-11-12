package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;

public record ShiftSummary(
        StaffingPolicyTypes staffingPolicy,
        KitchenPolicyTypes freshnessPolicy,
        List<HouseKeeper> houseKeeping,
        List<String> resting,
        List<String> exhausted) {
}
