package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenDispatch;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class KitchenDispatchTest {

    private static final int A_NIGHT = 6;
    private static final int NO_DEMAND = 0;
    private static final int PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET = 10;
    private static final NonMetamorphableSpecies PLANTAGENET = new SpeciesFactory(new DietFactory())
            .createStaffSpecies("PLANTAGENET");

    @Mock
    private Pantry pantry;
    @Mock
    private Travellers travellers;

    private final Map<FoodType, Integer> demands = new EnumMap<>(FoodType.class);
    private final Set<FoodType> expiringFoodTypes = EnumSet.noneOf(FoodType.class);
    private final List<Employee> available = new ArrayList<>();

    private KitchenDispatch kitchenDispatch;

    @BeforeEach
    void setUp() {
        kitchenDispatch = new KitchenDispatch(pantry, travellers, A_NIGHT);
        when(travellers.demandFor(any(), eq(A_NIGHT)))
                .thenAnswer(invocation -> demands.getOrDefault(invocation.getArgument(0), NO_DEMAND));
        when(pantry.hasExpiringReserveAt(any(), eq(A_NIGHT)))
                .thenAnswer(invocation -> expiringFoodTypes.contains(invocation.getArgument(0)));
    }

    @Test
    void givenHalfOrMoreExpires_whenAssign_thenFreshnessPolicyIsFreshnessFirst() {
        givenHalfOrMoreExpiring();

        kitchenDispatch.assign(available);

        assertEquals(KitchenPolicyTypes.FRESHNESS_FIRST, kitchenDispatch.getKitchenPolicy());
    }

    @Test
    void givenLessThanHalfExpires_whenAssign_thenFreshnessPolicyIsServiceFirst() {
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
        when(pantry.halfOrMoreExpires(A_NIGHT)).thenReturn(true);
    }

    private void givenLessThanHalfExpiring() {
        when(pantry.halfOrMoreExpires(A_NIGHT)).thenReturn(false);
    }
}
