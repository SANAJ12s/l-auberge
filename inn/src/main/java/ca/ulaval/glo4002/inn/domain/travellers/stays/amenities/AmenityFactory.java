package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;

public class AmenityFactory {

    private final DietFactory dietFactory;

    public AmenityFactory(DietFactory dietFactory) {
        this.dietFactory = dietFactory;
    }

    public Amenity createAmenity(String amenity, String diet) {
        AmenityType amenityType = AmenityType.fromString(amenity);
        if (amenityType == null) {
            return null;
        }

        return switch (amenityType) {
            case SET_MENU -> new SetMenuAmenity();
            case HALF_BOARD -> new HalfBoardAmenity();
            case CHOSEN_DIET -> createChosenDietAmenity(diet);
        };
    }

    private Amenity createChosenDietAmenity(String diet) {
        Diet chosenDiet = dietFactory.createDiet(diet);
        if (chosenDiet == null) {
            return null;
        }
        return new ChosenDietAmenity(chosenDiet);
    }
}
