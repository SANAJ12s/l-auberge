package ca.ulaval.glo4002.inn.domain.species;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.diet.PortionWidthdrawal;

import java.util.List;

public class Traveller {

    private final ExistenceNumber existenceNumber;
    private final String name;
    private final Species species;
    private final int massKg;

    public Traveller(ExistenceNumber existenceNumber, String name, Species species, int massKg) {
        this.existenceNumber = existenceNumber;
        this.name = name;
        this.species = species;
        this.massKg = massKg;
    }

    public Servings eatNightlyServings() {
        int requiredPortions = calculateNightlyFoodNeedInPortions();
        List<PortionWidthdrawal> portionWidthdrawals = species.eat(requiredPortions);

        return compileNightlyServings(requiredPortions, portionWidthdrawals);
    }

    private int calculateNightlyFoodNeedInPortions() {
        return (int) Math.ceil(massKg / 40.0);
    }

    private Servings compileNightlyServings(int requiredPortions, List<PortionWidthdrawal> portionWithdrawals) {
        Servings nightlyServings = new Servings();

        for (PortionWidthdrawal portionWithdrawal : portionWithdrawals) {
            FoodType foodType = portionWithdrawal.foodType();
            int receivedPortions = portionWithdrawal.portions();

            Serving serving = createServing(foodType, requiredPortions, receivedPortions);
            nightlyServings.addServing(serving);
        }

        return nightlyServings;
    }

    private Serving createServing(FoodType foodType, int requiredPortions, int receivedPortions) {
        return new Serving(existenceNumber, foodType, requiredPortions, receivedPortions);
    }

}
