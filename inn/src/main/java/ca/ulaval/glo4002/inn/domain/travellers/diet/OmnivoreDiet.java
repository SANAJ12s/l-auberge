package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

public class OmnivoreDiet implements Diet {

    private final Servable servable;

    public OmnivoreDiet(Servable servable) {
        this.servable = servable;
    }

    public List<PortionWidthdrawal> consume(int portions) {
        int portionsOfEach = calculatePortionsForEachFoodType(portions);

        PortionWidthdrawal plantWithdrawal = servable.withdrawPlantPortions(portionsOfEach);
        PortionWidthdrawal meatWithdrawal = servable.withdrawMeatPortions(portionsOfEach);

        return List.of(plantWithdrawal, meatWithdrawal);
    }

    private int calculatePortionsForEachFoodType(int portions) {
        return (int) Math.ceil((double) portions / 2);
    }
}
