package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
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
import ca.ulaval.glo4002.inn.domain.staff.dispatch.ServiceDispatch;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ServiceDispatchTest {

    private static final int A_NIGHT = 6;
    private static final String AN_EMPLOYEE_NAME = "A";
    private static final String ANOTHER_EMPLOYEE_NAME = "B";
    private static final SpeciesFactory SPECIES_FACTORY = new SpeciesFactory(new DietFactory());
    private static final NonMetamorphableSpecies QUIDAM = SPECIES_FACTORY.createStaffSpecies("QUIDAM");
    private static final NonMetamorphableSpecies PYROPHORE = SPECIES_FACTORY.createStaffSpecies("PYROPHORE");
    private static final NonMetamorphableSpecies PLANTAGENET = SPECIES_FACTORY.createStaffSpecies("PLANTAGENET");
    private static final NonMetamorphableSpecies MERFOLK = SPECIES_FACTORY.createStaffSpecies("MERFOLK");
    private static final NonMetamorphableSpecies MENHIR = SPECIES_FACTORY.createStaffSpecies("MENHIR");
    private static final int NO_DEMAND = 0;
    private static final int A_MEAT_DEMAND = 6;
    private static final int A_PLANT_DEMAND = 4;
    private static final int PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET = 10;
    private static final int PLANT_DEMAND_ABOVE_ONE_PLANTAGENET = 12;
    private static final int MINERAL_DEMAND_COVERED_BY_ONE_MENHIR = 12;
    private static final int ONE_EMPLOYEE = 1;

    @Mock
    private Travellers travellers;

    private final Map<FoodType, Integer> demands = new EnumMap<>(FoodType.class);
    private final List<Employee> available = new ArrayList<>();

    private ServiceDispatch serviceDispatch;

    @BeforeEach
    void setUp() {
        serviceDispatch = new ServiceDispatch(travellers, new KitchenAssignment(), A_NIGHT);
        when(travellers.demandFor(any(), eq(A_NIGHT)))
                .thenAnswer(invocation -> demands.getOrDefault(invocation.getArgument(0), NO_DEMAND));
    }

    @Test
    void givenTwoCandidates_whenAssign_thenBestYieldCooks() {
        addAvailable(QUIDAM);
        Employee pyrophore = addAvailable(PYROPHORE);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);

        serviceDispatch.assign(available);

        assertEquals(Post.KITCHEN, pyrophore.getCurrentPost());
    }

    @Test
    void givenEqualYields_whenAssign_thenFirstByNameCooks() {
        addAvailable(ANOTHER_EMPLOYEE_NAME, PLANTAGENET);
        Employee firstByName = addAvailable(AN_EMPLOYEE_NAME, PLANTAGENET);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        serviceDispatch.assign(available);

        assertEquals(Post.KITCHEN, firstByName.getCurrentPost());
    }

    @Test
    void givenDemandAboveOneYield_whenAssign_thenCooksAreAddedUntilCovered() {
        addAvailable(AN_EMPLOYEE_NAME, PLANTAGENET);
        Employee plantagenet = addAvailable(ANOTHER_EMPLOYEE_NAME, PLANTAGENET);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_ABOVE_ONE_PLANTAGENET);

        serviceDispatch.assign(available);

        assertEquals(Post.KITCHEN, plantagenet.getCurrentPost());
    }

    @Test
    void givenDemandCoveredByOneCook_whenAssign_thenSecondCandidateStaysAvailable() {
        addAvailable(PLANTAGENET);
        addAvailable(MERFOLK);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        serviceDispatch.assign(available);

        assertEquals(ONE_EMPLOYEE, available.size());
    }

    @Test
    void givenOnlyZeroYieldEmployees_whenAssign_thenNobodyCooks() {
        Employee plantagenet = addAvailable(PLANTAGENET);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);

        serviceDispatch.assign(available);

        assertNull(plantagenet.getCurrentPost());
    }

    @Test
    void givenMeatAndMineralDemands_whenAssign_thenMenhirCooksMeat() {
        addAvailable(PLANTAGENET);
        Employee menhir = addAvailable(MENHIR);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);
        givenDemand(FoodType.PLANT, A_PLANT_DEMAND);
        givenDemand(FoodType.MINERAL, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        serviceDispatch.assign(available);

        assertEquals(FoodType.MEAT, menhir.getCurrentFoodType());
    }

    private Employee addAvailable(NonMetamorphableSpecies species) {
        return addAvailable(species.type().name(), species);
    }

    private Employee addAvailable(String staffName, NonMetamorphableSpecies species) {
        Employee employee = new Employee(staffName, species);
        available.add(employee);
        return employee;
    }

    private void givenDemand(FoodType foodType, int demand) {
        demands.put(foodType, demand);
    }
}
