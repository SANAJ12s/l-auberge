package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;

public class FoodReserveShift {

    private final FoodType foodType;
    private final int demand;
    private final ArrayList<String> cooks;
    private final String freshnessKeeper;
    private final int stockAtServiceTime;

    public FoodReserveShift(FoodType foodType) {

    }

}
