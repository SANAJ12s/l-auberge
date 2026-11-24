package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyFactory;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public class KitchenDispatch implements Dispatch {

    private final Pantry pantry;
    private final Travellers travellers;
    private final int night;
    private KitchenPolicyTypes kitchenPolicy;
    private KitchenPolicyFactory factory;

    public KitchenDispatch(Pantry pantry, Travellers travellers, int night) {
        this.pantry = pantry;
        this.travellers = travellers;
        this.night = night;
        this.factory = new KitchenPolicyFactory();
    }

    @Override
    public void assign(List<Employee> available) {
        kitchenPolicy = KitchenPolicyTypes.forNight(pantry, night);

        FreshnessDispatch freshness = new FreshnessDispatch(pantry, night);
        ServiceDispatch service = new ServiceDispatch(pantry, travellers, night);

        KitchenPolicyStrategy strategy = factory.createKitchenStrategy(kitchenPolicy);
        strategy.assignStaff(freshness, service, available);
    }

    public KitchenPolicyTypes getKitchenPolicy() {
        return kitchenPolicy;
    }
}
