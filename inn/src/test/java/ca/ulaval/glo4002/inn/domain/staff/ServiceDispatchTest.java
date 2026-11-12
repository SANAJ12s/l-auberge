package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.ServiceDispatch;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceDispatchTest {

    private static final String AN_EMPLOYEE_NAME = "A";
    private static final String ANOTHER_EMPLOYEE_NAME = "B";
    private static final int NO_DEMAND = 0;
    private static final int A_MEAT_DEMAND = 6;
    private static final int A_PLANT_DEMAND = 4;
    private static final int PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET = 10;
    private static final int PLANT_DEMAND_ABOVE_ONE_PLANTAGENET = 12;
    private static final int MINERAL_DEMAND_COVERED_BY_ONE_MENHIR = 12;
    private static final int ONE_EMPLOYEE = 1;

    @Mock
    private Pantry pantry;
    @Mock
    private Travellers travellers;

    private final Map<FoodType, Integer> demands = new EnumMap<>(FoodType.class);
    private final List<Employee> available = new ArrayList<>();

    private ServiceDispatch serviceDispatch;

    @BeforeEach
    void setUp() {
        serviceDispatch = new ServiceDispatch(pantry, travellers);
        when(travellers.demandFor(any()))
                .thenAnswer(invocation -> demands.getOrDefault(invocation.getArgument(0), NO_DEMAND));
    }

    @Test
    void givenTwoCandidates_whenAssign_thenBestYieldCooks() {
        addAvailable(Species.QUIDAM);
        Employee pyrophore = addAvailable(Species.PYROPHORE);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);

        serviceDispatch.assign(available);

        assertEquals(Post.KITCHEN, pyrophore.getCurrentPost());
    }

    @Test
    void givenEqualYields_whenAssign_thenFirstByNameCooks() {
        addAvailable(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        Employee firstByName = addAvailable(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        serviceDispatch.assign(available);

        assertEquals(Post.KITCHEN, firstByName.getCurrentPost());
    }

    @Test
    void givenDemandAboveOneYield_whenAssign_thenCooksAreAddedUntilCovered() {
        addAvailable(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        Employee plantagenet = addAvailable(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_ABOVE_ONE_PLANTAGENET);

        serviceDispatch.assign(available);

        assertEquals(Post.KITCHEN, plantagenet.getCurrentPost());
    }

    @Test
    void givenDemandCoveredByOneCook_whenAssign_thenSecondCandidateStaysAvailable() {
        addAvailable(Species.PLANTAGENET);
        addAvailable(Species.MERFOLK);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        serviceDispatch.assign(available);

        assertEquals(ONE_EMPLOYEE, available.size());
    }

    @Test
    void givenOnlyZeroYieldEmployees_whenAssign_thenNobodyCooks() {
        Employee plantagenet = addAvailable(Species.PLANTAGENET);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);

        serviceDispatch.assign(available);

        assertNull(plantagenet.getCurrentPost());
    }

    @Test
    void givenMeatAndMineralDemands_whenAssign_thenMenhirCooksMeat() {
        addAvailable(Species.PLANTAGENET);
        Employee menhir = addAvailable(Species.MENHIR);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);
        givenDemand(FoodType.PLANT, A_PLANT_DEMAND);
        givenDemand(FoodType.MINERAL, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        serviceDispatch.assign(available);

        assertEquals(FoodType.MEAT, menhir.getCurrentFoodType());
    }

    private Employee addAvailable(Species species) {
        return addAvailable(species.name(), species);
    }

    private Employee addAvailable(String staffName, Species species) {
        Employee employee = new Employee(staffName, species);
        available.add(employee);
        return employee;
    }

    private void givenDemand(FoodType foodType, int demand) {
        demands.put(foodType, demand);
    }
}
