package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.Post;

public class FreshnessDispatch implements Dispatch {

    private final Pantry pantry;
    private final int night;

    public FreshnessDispatch(Pantry pantry, int night) {
        this.pantry = pantry;
        this.night = night;
    }

    @Override
    public void assign(List<Employee> available) {
        pantry.resetFreshness();
        for (FoodType foodType : FoodType.inKitchenOrder()) {
            if (!pantry.hasExpiringReserveAt(foodType, night)) {
                continue;
            }
            available.stream()
                    .filter(e -> e.produces(foodType))
                    .min(Comparator.comparingInt((Employee e) -> e.cookingYield(foodType))
                            .thenComparing(Employee::getName))
                    .ifPresent(e -> {
                        e.assignPost(Post.FRESHNESS, foodType);
                        pantry.keepFresh(foodType, e.getName());
                        available.remove(e);
                    });
        }
    }
}
