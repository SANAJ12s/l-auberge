package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenAssignment;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenDispatch;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenSupply;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.PantryStatus;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.ShiftReport;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class KitchenDispatchTest {

    private static final int A_NIGHT = 6;
    private static final int NO_DEMAND = 0;
    private static final int PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET = 10;
    private static final NonMetamorphableSpecies PLANTAGENET = new SpeciesFactory(new DietFactory())
            .createStaffSpecies("PLANTAGENET");

    @Mock
    private KitchenSupply pantry;
    @Mock
    private Travellers travellers;

    private final Map<FoodType, Integer> demands = new EnumMap<>(FoodType.class);
    private final Set<FoodType> expiringFoodTypes = EnumSet.noneOf(FoodType.class);
    private final List<Employee> available = new ArrayList<>();
    private boolean halfOrMoreExpires;

    private KitchenDispatch kitchenDispatch;

    @BeforeEach
    void setUp() {
        kitchenDispatch = new KitchenDispatch(pantry, travellers, A_NIGHT);
        lenient().when(travellers.demandFor(any(), eq(A_NIGHT)))
                .thenAnswer(invocation -> demands.getOrDefault(invocation.getArgument(0), NO_DEMAND));
        lenient().when(pantry.statusAt(A_NIGHT))
                .thenAnswer(invocation -> new PantryStatus(halfOrMoreExpires, expiringFoodTypes));
    }

    @Test
    void whenPost_thenIsKitchen() {
        assertEquals(Post.KITCHEN, kitchenDispatch.post());
    }

    @Test
    void givenHalfOrMoreExpires_whenAssign_thenKitchenPolicyIsFreshnessFirst() {
        givenHalfOrMoreExpiring();

        kitchenDispatch.assign(available);

        assertEquals(KitchenPolicyTypes.FRESHNESS_FIRST, kitchenDispatch.getKitchenPolicy());
    }

    @Test
    void givenLessThanHalfExpires_whenAssign_thenKitchenPolicyIsServiceFirst() {
        givenLessThanHalfExpiring();

        kitchenDispatch.assign(available);

        assertEquals(KitchenPolicyTypes.SERVICE_FIRST, kitchenDispatch.getKitchenPolicy());
    }

    @Test
    void givenFreshnessFirst_whenAssign_thenKeeperIsPostedBeforeCooks() {
        Employee plantagenet = addAvailable(PLANTAGENET);
        givenHalfOrMoreExpiring();
        givenExpiringReserve(FoodType.PLANT);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        kitchenDispatch.assign(available);

        assertEquals(Post.FRESHNESS, plantagenet.getCurrentPost());
    }

    @Test
    void givenServiceFirst_whenAssign_thenCooksArePostedBeforeKeeper() {
        Employee plantagenet = addAvailable(PLANTAGENET);
        givenLessThanHalfExpiring();
        givenExpiringReserve(FoodType.PLANT);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        kitchenDispatch.assign(available);

        assertEquals(Post.KITCHEN, plantagenet.getCurrentPost());
    }

    @Test
    void whenAssign_thenAssignmentIsPreparedInPantry() {
        kitchenDispatch.assign(available);

        verify(pantry).prepare(any(KitchenAssignment.class));
    }

    @Test
    void givenHalfOrMoreExpires_whenReportTo_thenKitchenPolicyIsReported() {
        givenHalfOrMoreExpiring();
        kitchenDispatch.assign(available);
        ShiftReport report = new ShiftReport();

        kitchenDispatch.reportTo(report);

        assertEquals(KitchenPolicyTypes.FRESHNESS_FIRST, report.kitchenPolicy());
    }

    private Employee addAvailable(NonMetamorphableSpecies species) {
        Employee employee = new Employee(species.type().name(), species);
        available.add(employee);
        return employee;
    }

    private void givenDemand(FoodType foodType, int demand) {
        demands.put(foodType, demand);
    }

    private void givenExpiringReserve(FoodType foodType) {
        expiringFoodTypes.add(foodType);
    }

    private void givenHalfOrMoreExpiring() {
        halfOrMoreExpires = true;
    }

    private void givenLessThanHalfExpiring() {
        halfOrMoreExpires = false;
    }
}
