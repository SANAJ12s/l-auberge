package ca.ulaval.glo4002.inn.domain.travellers.diet;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

import java.util.List;

public class OmnivoreDiet implements Diet {

    private final Pantry pantry;

    public OmnivoreDiet(Pantry pantry) {
        this.pantry = pantry;
    }

    public List<PortionWidthdrawal> consume(int portions) {
        int portionsOfEach = calculatePortionsForEachFoodType(portions);

        PortionWidthdrawal plantWithdrawal = pantry.withdrawPlantPortions(portionsOfEach);
        PortionWidthdrawal meatWithdrawal = pantry.withdrawMeatPortions(portionsOfEach);

        return List.of(plantWithdrawal, meatWithdrawal);
    }

    private int calculatePortionsForEachFoodType(int portions) {
        return -1;
    }
}
