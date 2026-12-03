package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.Post;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerRegistry;

public class ServiceDispatch {

    private final TravellerRegistry travellerRegistry;
    private final KitchenAssignment kitchenAssignment;
    private final int night;

    public ServiceDispatch(TravellerRegistry travellerRegistry, KitchenAssignment kitchenAssignment, int night) {
        this.travellerRegistry = travellerRegistry;
        this.kitchenAssignment = kitchenAssignment;
        this.night = night;
    }

    public void assign(List<Employee> available) {
        for (FoodType foodType : FoodType.inKitchenOrder()) {
            int demand = travellerRegistry.demandFor(foodType, night);
            kitchenAssignment.setDemand(foodType, demand);
            int capacity = 0;

            while (capacity < demand) {
                Employee bestCook = bestCookFor(available, foodType);
                if (bestCook == null) {
                    break;
                }

                bestCook.assignPost(Post.KITCHEN, foodType);
                available.remove(bestCook);
                capacity += bestCook.cookingYield(foodType);
                kitchenAssignment.addCook(foodType, bestCook);
            }
        }
    }

    private Employee bestCookFor(List<Employee> available, FoodType foodType) {
        return available.stream()
                .filter(employee -> employee.produces(foodType))
                .sorted(Comparator
                        .comparingInt((Employee employee) -> employee.cookingYield(foodType))
                        .reversed()
                        .thenComparing(Employee::getName))
                .findFirst()
                .orElse(null);
    }
}
