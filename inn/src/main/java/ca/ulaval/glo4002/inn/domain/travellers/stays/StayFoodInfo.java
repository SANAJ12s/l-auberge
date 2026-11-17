package ca.ulaval.glo4002.inn.domain.travellers.stays;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

import java.util.List;

public record StayFoodInfo(int appetite, List<FoodType> chosenDiet) {
}
