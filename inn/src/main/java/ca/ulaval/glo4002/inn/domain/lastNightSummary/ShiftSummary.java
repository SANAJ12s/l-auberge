package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.FreshnessPolicy;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;

public record ShiftSummary(
        StaffingPolicy staffingPolicy,
        FreshnessPolicy freshnessPolicy,
        List<HouseKeeper> houseKeeping,
        List<String> resting,
        List<String> exhausted) {
}
