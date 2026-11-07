package ca.ulaval.glo4002.inn.domain.lastNightSummary;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.staff.FreshnessPolicy;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LastNightSummarySnapshotterTest {

    private static final Departures ANY_DEPARTURES = new Departures();
    private static final Servings ANY_SERVINGS = new Servings();
    private static final int A_NIGHT = 67;
    private static final List<ReserveSummary> SOME_RESERVES = List.of(
            new ReserveSummary(FoodType.MEAT, 12, List.of("Brann"), 10, null, 40));
    private static final Shift A_SHIFT = new Shift(StaffingPolicy.HOUSEKEEPING_FIRST,
            FreshnessPolicy.SERVICE_FIRST, List.of(), List.of(), List.of("Aquarelle"), List.of("Aliqua"));
    private static final Shift A_SHIFT_WITH_RESERVES = new Shift(StaffingPolicy.HOUSEKEEPING_FIRST,
            FreshnessPolicy.SERVICE_FIRST, List.of(), SOME_RESERVES, List.of("Aquarelle"), List.of("Aliqua"));
    private static final LastNightSummary A_SUMMARY = new LastNightSummary(A_NIGHT, ANY_SERVINGS,
            ANY_DEPARTURES, A_SHIFT_WITH_RESERVES);

    @Mock
    Pantry pantry;

    LastNightSummarySnapshotter lastNightSummarySnapshotter;

    @BeforeEach
    public void setUp() {
        lastNightSummarySnapshotter = new LastNightSummarySnapshotter();
    }

    @Test
    void whenSnapshotLastNightSummary_thenPantryAddsServingsToSnapshot() {
        lastNightSummarySnapshotter.snapshotLastNightSummary(A_NIGHT, pantry, ANY_DEPARTURES, A_SHIFT);

        verify(pantry).addServingSnapshot(ANY_SERVINGS);
    }

    @Test
    void whenSnapshotLastNightSummary_thenSummaryHasPantryReserves() {
        when(pantry.summarizeReserves()).thenReturn(SOME_RESERVES);

        LastNightSummary summary = lastNightSummarySnapshotter.snapshotLastNightSummary(A_NIGHT, pantry,
                ANY_DEPARTURES, A_SHIFT);

        assertEquals(A_SUMMARY, summary);
    }

}
