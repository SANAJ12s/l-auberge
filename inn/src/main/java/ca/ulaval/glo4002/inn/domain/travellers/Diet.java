package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

// savoir quoi manger determiner portion !
public enum Diet {

    // repenser en OO -> si bout de code donnée pas a lui déplacer, hierarchie de
    // classe !! varier du code et non état !
    // enum rare en domaine, logique d'affaire devrait pas toucher enum ! surtout
    // pas méthode dans domaine !!
    // pov OO enum non encapsulé ! revoir autre enum -> lanes consulat, species !!
    // diag. séquence en escalier !! (EXERCICE tout void + pas de if !!!)
    OMNIVORE(FoodType.MEAT, FoodType.PLANT),
    CARNIVORE(FoodType.MEAT),
    HERBIVORE(FoodType.PLANT),
    LITHOVORE(FoodType.MINERAL);

    private final List<FoodType> foodTypes;

    Diet(FoodType... foodTypes) {
        this.foodTypes = List.of(foodTypes);
    }

    public List<FoodType> getFoodTypes() {
        return foodTypes;
    }
}
