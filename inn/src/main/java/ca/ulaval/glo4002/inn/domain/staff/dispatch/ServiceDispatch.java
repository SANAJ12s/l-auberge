package ca.ulaval.glo4002.inn.domain.staff.dispatch;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.staff.Employee;
import ca.ulaval.glo4002.inn.domain.staff.Post;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

public class ServiceDispatch implements Dispatch {

    private final Pantry pantry;
    private final Travellers travellers;
    private final int night;

    public ServiceDispatch(Pantry pantry, Travellers travellers, int night) {
        this.pantry = pantry;
        this.travellers = travellers;
        this.night = night;
    }

    @Override
    public void assign(List<Employee> available) {
        pantry.resetCooks();
        for (FoodType foodType : FoodType.inKitchenOrder()) {
            int demand = travellers.demandFor(foodType, night);
            pantry.setDemand(foodType, demand);
            int capacity = 0;

            while (capacity < demand) {
                Employee bestCook = bestCookFor(available, foodType);
                if (bestCook == null) {
                    break;
                }

                bestCook.assignPost(Post.KITCHEN, foodType);
                available.remove(bestCook);
                capacity += bestCook.cookingYield(foodType);
                pantry.addCook(foodType, bestCook);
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
