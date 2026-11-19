package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public record StayFoodInfo(int appetite, List<FoodType> chosenDiet) {
}
