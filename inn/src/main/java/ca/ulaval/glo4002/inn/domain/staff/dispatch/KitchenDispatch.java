package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.Post;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyFactory;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public class KitchenDispatch implements Dispatch {

    private final KitchenSupply pantry;
    private final Travellers travellers;
    private final int night;
    private final KitchenPolicyFactory factory;
    private final KitchenAssignment kitchenAssignment;
    private KitchenPolicyTypes kitchenPolicy;

    public KitchenDispatch(KitchenSupply pantry, Travellers travellers, int night) {
        this.pantry = pantry;
        this.travellers = travellers;
        this.night = night;
        this.factory = new KitchenPolicyFactory();
        this.kitchenAssignment = new KitchenAssignment();
    }

    @Override
    public Post post() {
        return Post.KITCHEN;
    }

    @Override
    public void assign(List<Employee> available) {
        PantryStatus pantryStatus = pantry.statusAt(night);
        kitchenPolicy = KitchenPolicyTypes.forStatus(pantryStatus);

        FreshnessDispatch freshness = new FreshnessDispatch(pantryStatus, kitchenAssignment);
        ServiceDispatch service = new ServiceDispatch(travellers, kitchenAssignment, night);

        KitchenPolicyStrategy strategy = factory.createKitchenStrategy(kitchenPolicy);
        strategy.assignStaff(freshness, service, available);

        pantry.prepare(kitchenAssignment);
    }

    @Override
    public void reportTo(ShiftReport report) {
        report.recordKitchenPolicy(kitchenPolicy);
    }

    public KitchenPolicyTypes getKitchenPolicy() {
        return kitchenPolicy;
    }
}
