package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

import ca.ulaval.glo4002.inn.domain.travellers.diet.Diet;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietType;

public class AmenityFactory {

    private final DietFactory dietFactory;

    public AmenityFactory(DietFactory dietFactory) {
        this.dietFactory = dietFactory;
    }

    public Amenity createAmenity(String amenity, String diet) {
        return create(AmenityType.fromString(amenity), dietFactory.createDiet(diet));
    }

    public Amenity createAmenity(AmenityType amenityType, DietType chosenDietType) {
        Diet chosenDiet = chosenDietType == null ? null : dietFactory.createDiet(chosenDietType);
        return create(amenityType, chosenDiet);
    }

    private Amenity create(AmenityType amenityType, Diet chosenDiet) {
        if (amenityType == null) {
            return null;
        }

        return switch (amenityType) {
            case SET_MENU -> new SetMenuAmenity();
            case HALF_BOARD -> new HalfBoardAmenity();
            case CHOSEN_DIET -> createChosenDietAmenity(chosenDiet);
        };
    }

    private Amenity createChosenDietAmenity(Diet chosenDiet) {
        if (chosenDiet == null) {
            return null;
        }
        return new ChosenDietAmenity(chosenDiet);
    }
}
