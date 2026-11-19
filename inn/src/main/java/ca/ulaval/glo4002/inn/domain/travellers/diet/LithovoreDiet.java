package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

public class LithovoreDiet implements Diet {

    private final Servable servable;

    public LithovoreDiet(Servable servable) {
        this.servable = servable;
    }

    public List<PortionWidthdrawal> consume(int portions) {
        PortionWidthdrawal mineralWithdrawal = servable.withdrawMineralPortions(portions);
        return List.of(mineralWithdrawal);
    }
}
