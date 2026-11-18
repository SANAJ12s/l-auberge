package ca.ulaval.glo4002.inn.domain.travellers.diet;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

import java.util.List;

public class HerbivoreDiet implements Diet {

    private final Pantry pantry;

    public HerbivoreDiet(Pantry pantry) {
        this.pantry = pantry;
    }

    public List<PortionWidthdrawal> consume(int portions) {
        PortionWidthdrawal plantWithdrawal = pantry.withdrawPlantPortions(portions);
        return List.of(plantWithdrawal);
    }
}
