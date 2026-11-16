package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public class AmenityFactory {

    public AmenitySubscribable createAmenitySubscribable(AmenityType amenityType, FoodType chosenDiet) {
        return switch (amenityType) {
            case SET_MENU -> new SetMenuAmenity();
            case HALF_BOARD -> new HalfBoardAmenity();
            case CHOSEN_DIET -> new ChosenDietAmenity(chosenDiet);
        };
    }
}
