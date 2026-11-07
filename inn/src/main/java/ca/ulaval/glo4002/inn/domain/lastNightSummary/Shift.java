package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.FreshnessPolicy;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;

public record Shift(
        StaffingPolicy staffingPolicy,
        FreshnessPolicy freshnessPolicy,
        List<HouseKeeper> houseKeeping,
        List<ReserveSummary> reserves,
        List<String> resting,
        List<String> exhausted) {

    public static Shift empty() {
        return new Shift(null, null, List.of(), List.of(), List.of(), List.of());
    }
}
