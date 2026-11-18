package ca.ulaval.glo4002.inn.domain.travellers.diet;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

import java.util.List;

public class CarnivoreDiet implements Diet {

    private final Pantry pantry;

    public CarnivoreDiet(Pantry pantry) {
        this.pantry = pantry;
    }

    public List<PortionWidthdrawal> consume(int portions) {
        PortionWidthdrawal meatWithdrawal = pantry.withdrawMeatPortions(portions);
        return List.of(meatWithdrawal);
    }
}
