package ca.ulaval.glo4002.inn.domain.travellers.diet;

import ca.ulaval.glo4002.inn.domain.pantry.Pantry;

import java.util.List;

public class LithovoreDiet implements Diet {

    private final Pantry pantry;

    public LithovoreDiet(Pantry pantry) {
        this.pantry = pantry;
    }

    public List<PortionWidthdrawal> consume(int portions) {
        PortionWidthdrawal mineralWithdrawal = pantry.withdrawMineralPortions(portions);
        return List.of(mineralWithdrawal);
    }
}
