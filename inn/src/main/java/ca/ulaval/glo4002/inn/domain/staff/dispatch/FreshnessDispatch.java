package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.Post;

public class FreshnessDispatch implements Assignable {

    private final PantryStatus pantryStatus;
    private final KitchenAssignment kitchenAssignment;

    public FreshnessDispatch(PantryStatus pantryStatus, KitchenAssignment kitchenAssignment) {
        this.pantryStatus = pantryStatus;
        this.kitchenAssignment = kitchenAssignment;
    }

    @Override
    public Post post() {
        return Post.FRESHNESS;
    }

    @Override
    public void assign(List<Employee> available) {
        for (FoodType foodType : FoodType.inKitchenOrder()) {
            if (!pantryStatus.hasExpiringReserve(foodType)) {
                continue;
            }
            available.stream()
                    .filter(e -> e.produces(foodType))
                    .min(Comparator.comparingInt((Employee e) -> e.cookingYield(foodType))
                            .thenComparing(Employee::getName))
                    .ifPresent(e -> {
                        e.assignPost(Post.FRESHNESS, foodType);
                        kitchenAssignment.keepFresh(foodType, e.getName());
                        available.remove(e);
                    });
        }
    }
}
