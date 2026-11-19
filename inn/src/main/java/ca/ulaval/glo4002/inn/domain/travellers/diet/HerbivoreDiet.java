package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

public class HerbivoreDiet implements Diet {

    private final Servable servable;

    public HerbivoreDiet(Servable servable) {
        this.servable = servable;
    }

    public List<PortionWidthdrawal> consume(int portions) {
        PortionWidthdrawal plantWithdrawal = servable.withdrawPlantPortions(portions);
        return List.of(plantWithdrawal);
    }
}
