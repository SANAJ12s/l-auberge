package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;

public record ShiftSummary(
        StaffingPolicy staffingPolicy,
        FreshnessPolicy freshnessPolicy,
        List<HouseKeeper> houseKeeping,
        List<ReserveSummary> reserves,
        List<String> resting,
        List<String> exhausted) {

    public static ShiftSummary empty() {
        return new ShiftSummary(null, null, List.of(), List.of(), List.of(), List.of());
    }
}
