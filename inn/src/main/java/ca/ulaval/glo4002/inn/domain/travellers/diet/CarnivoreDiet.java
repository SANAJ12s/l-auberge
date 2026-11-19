package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

public class CarnivoreDiet implements Diet {

    private final Servable servable;

    public CarnivoreDiet(Servable servable) {
        this.servable = servable;
    }

    public List<PortionWidthdrawal> consume(int portions) {
        PortionWidthdrawal meatWithdrawal = servable.withdrawMeatPortions(portions);
        return List.of(meatWithdrawal);
    }
}
