package ca.ulaval.glo4002.inn.domain.lastNightSummary;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;

import java.util.List;

public record Shift (
        StaffingPolicy staffingPolicy,
        FreshnessPolicy freshnessPolicy,
        List<HouseKeeper> houseKeeping,
        List<ReserveSummary> reserves,
        List<String> resting,
        List<String> exhausted
){}
