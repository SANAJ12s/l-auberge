package ca.ulaval.glo4002.inn.domain.travellers.diet;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public record PortionWidthdrawal(
        int portions,
        FoodType foodType
) {
}
