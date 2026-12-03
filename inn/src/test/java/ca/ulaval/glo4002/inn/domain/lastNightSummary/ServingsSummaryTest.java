package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.ServedMeal;
import ca.ulaval.glo4002.inn.domain.pantry.ServedPortion;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServingsSummaryTest {

    private static final ExistenceNumber AN_EXISTENCE_NUMBER = new ExistenceNumber("EX-01");
    private static final int A_REQUIRED_QUANTITY = 2;
    private static final int A_RECEIVED_QUANTITY = 1;
    private static final ServedPortion A_SERVED_PLANT_PORTION = new ServedPortion(FoodType.PLANT, A_REQUIRED_QUANTITY,
            A_RECEIVED_QUANTITY);
    private static final ServedPortion A_SERVED_MEAT_PORTION = new ServedPortion(FoodType.MEAT, A_REQUIRED_QUANTITY,
            A_REQUIRED_QUANTITY);

    @Test
    void whenRecordingAServedMeal_thenOneServingIsAddedPerServedPortion() {
        ServingsSummary servingsSummary = new ServingsSummary();
        ServedMeal servedMeal = new ServedMeal(List.of(A_SERVED_PLANT_PORTION, A_SERVED_MEAT_PORTION));

        servingsSummary.record(AN_EXISTENCE_NUMBER, servedMeal);

        assertEquals(List.of(
                        new Serving(AN_EXISTENCE_NUMBER, FoodType.PLANT, A_REQUIRED_QUANTITY, A_RECEIVED_QUANTITY),
                        new Serving(AN_EXISTENCE_NUMBER, FoodType.MEAT, A_REQUIRED_QUANTITY, A_REQUIRED_QUANTITY)),
                servingsSummary.getAllServings());
    }
}
