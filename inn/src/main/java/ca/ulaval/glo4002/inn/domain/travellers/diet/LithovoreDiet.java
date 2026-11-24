package ca.ulaval.glo4002.inn.domain.travellers.diet;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Portion;

public record LithovoreDiet() implements Diet {

    @Override
    public DietType type() {
        return DietType.LITHOVORE;
    }

    @Override
    public List<Portion> portionsFor(int appetite) {
        return List.of(new Portion(FoodType.MINERAL, appetite));
    }
}
