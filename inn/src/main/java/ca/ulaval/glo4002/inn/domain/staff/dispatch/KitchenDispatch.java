package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyFactory;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerRegistery;

public class KitchenDispatch {

    private final KitchenSupply kitchenSupply;
    private final TravellerRegistery travellerRegistery;
    private final int night;
    private final KitchenPolicyFactory factory;
    private final KitchenAssignment kitchenAssignment;
    private KitchenPolicyTypes kitchenPolicy;

    public KitchenDispatch(KitchenSupply pantry, TravellerRegistery travellerRegistery, int night) {
        this.kitchenSupply = pantry;
        this.travellerRegistery = travellerRegistery;
        this.night = night;
        this.factory = new KitchenPolicyFactory();
        this.kitchenAssignment = new KitchenAssignment();
    }

    public void assign(List<Employee> available) {
        PantryStatus pantryStatus = kitchenSupply.statusAt(night);
        kitchenPolicy = KitchenPolicyTypes.forStatus(pantryStatus);

        FreshnessDispatch freshness = new FreshnessDispatch(pantryStatus, kitchenAssignment);
        ServiceDispatch service = new ServiceDispatch(travellerRegistery, kitchenAssignment, night);

        KitchenPolicyStrategy strategy = factory.createKitchenStrategy(kitchenPolicy);
        strategy.assignStaff(freshness, service, available);

        kitchenSupply.prepare(kitchenAssignment);
    }

    public void reportTo(ShiftReport report) {
        report.recordKitchenPolicy(kitchenPolicy);
    }

    public KitchenPolicyTypes getKitchenPolicy() {
        return kitchenPolicy;
    }
}
