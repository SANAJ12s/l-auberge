package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
public class LastNightSummarySnapshotterTest {

    private static final Departures ANY_DEPARTURES = new Departures();
    private static final Servings ANY_SERVINGS = new Servings();
    private static final int A_NIGHT = 67;

    @Mock
    Pantry pantry;

    LastNightSummarySnapshotter lastNightSummarySnapshotter;

    @BeforeEach
    public void setUp() {
        lastNightSummarySnapshotter = new LastNightSummarySnapshotter(pantry, ANY_DEPARTURES, A_NIGHT);
    }

    @Test
    void whensnapshotLastNightSummary_thenPantryAddsServingsToSnapshot() {
        lastNightSummarySnapshotter.snapshotLastNightSummary();

        verify(pantry).addServingSnapshot(ANY_SERVINGS);
    }

    @Test
    void whensnapshotLastNightSummary_thenReturnLastNightSummary() {
        Serving aServing = new Serving(new ExistanceNumber("1"), FoodType.MEAT, 2, 2);
        doAnswer(invocation -> {
            Servings snapshot = invocation.getArgument(0);
            snapshot.add(aServing);
            return null;
        }).when(pantry).addServingSnapshot(any());

        LastNightSummary summary = lastNightSummarySnapshotter.snapshotLastNightSummary();

        Servings expectedServings = new Servings();
        expectedServings.add(aServing);
        LastNightSummary expectedSummary = new LastNightSummary(A_NIGHT, expectedServings, ANY_DEPARTURES);
        assertEquals(expectedSummary, summary);
    }

}
