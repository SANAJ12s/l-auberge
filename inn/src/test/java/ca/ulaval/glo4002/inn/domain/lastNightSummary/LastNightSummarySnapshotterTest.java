package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import ca.ulaval.glo4002.inn.domain.travellers.Species;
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
    private static final LastNightSummary A_SUMMARY = new LastNightSummary(A_NIGHT, ANY_SERVINGS, ANY_DEPARTURES);

    @Mock
    Pantry pantry;

    LastNightSummarySnapshotter lastNightSummarySnapshotter;

    @BeforeEach
    public void setUp() {
        lastNightSummarySnapshotter = new LastNightSummarySnapshotter(pantry, ANY_DEPARTURES, A_NIGHT);
    }

    @Test
    void whensnapshotLastNightSummary_thenPantryAddsServingsToSnapshot() {
        lastNightSummarySnapshotter.snapshotLastNightSummary(A_NIGHT);

        verify(pantry).addServingSnapshot(ANY_SERVINGS);
    }

    @Test
    void whensnapshotLastNightSummary_thenReturnLastNightSummary() {

        LastNightSummary summary = lastNightSummarySnapshotter.snapshotLastNightSummary(A_NIGHT);

        assertEquals(A_SUMMARY, summary);
    }

}
