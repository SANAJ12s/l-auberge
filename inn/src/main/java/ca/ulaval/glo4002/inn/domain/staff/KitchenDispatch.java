package ca.ulaval.glo4002.inn.domain.staff;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public class KitchenDispatch implements Dispatch {

    private final Pantry pantry;
    private final Travellers travellers;
    private final int night;
    private FreshnessPolicy freshnessPolicy;

    public KitchenDispatch(Pantry pantry, Travellers travellers, int night) {
        this.pantry = pantry;
        this.travellers = travellers;
        this.night = night;
    }

    @Override
    public void assign(List<Employee> available) {
        freshnessPolicy = FreshnessPolicy.forNight(pantry, night);
        Dispatch freshness = new FreshnessDispatch(pantry, night);
        Dispatch cooking = new CookingDispatch(pantry, travellers);
        for (Dispatch dispatch : freshnessPolicy.order(freshness, cooking)) {
            dispatch.assign(available);
        }
    }

    public FreshnessPolicy getFreshnessPolicy() {
        return freshnessPolicy;
    }
}
