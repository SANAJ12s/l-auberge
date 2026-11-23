package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;

public class ShiftReport {

    private KitchenPolicyTypes kitchenPolicy;
    private final List<HouseKeeper> houseKeepers = new ArrayList<>();

    public void recordKitchenPolicy(KitchenPolicyTypes kitchenPolicy) {
        this.kitchenPolicy = kitchenPolicy;
    }

    public void recordHouseKeepers(List<HouseKeeper> houseKeepers) {
        this.houseKeepers.addAll(houseKeepers);
    }

    public KitchenPolicyTypes kitchenPolicy() {
        return kitchenPolicy;
    }

    public List<HouseKeeper> houseKeepers() {
        return List.copyOf(houseKeepers);
    }
}
