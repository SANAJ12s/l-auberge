package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.FreshnessDispatch;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.KitchenAssignment;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.PantryStatus;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FreshnessDispatchTest {

    private static final String AN_EMPLOYEE_NAME = "A";
    private static final String ANOTHER_EMPLOYEE_NAME = "B";
    private static final int ONE_EMPLOYEE = 1;
    private static final SpeciesFactory SPECIES_FACTORY = new SpeciesFactory(new DietFactory());
    private static final NonMetamorphableSpecies PLANTAGENET = SPECIES_FACTORY.createStaffSpecies("PLANTAGENET");
    private static final NonMetamorphableSpecies PYROPHORE = SPECIES_FACTORY.createStaffSpecies("PYROPHORE");
    private static final NonMetamorphableSpecies MENHIR = SPECIES_FACTORY.createStaffSpecies("MENHIR");

    private final Set<FoodType> expiringFoodTypes = EnumSet.noneOf(FoodType.class);
    private final List<Employee> available = new ArrayList<>();

    private KitchenAssignment kitchenAssignment;

    @BeforeEach
    void setUp() {
        kitchenAssignment = new KitchenAssignment();
    }

    @Test
    void givenAnExpiringReserve_whenAssign_thenLowestYieldKeepsItFresh() {
        addAvailable(PLANTAGENET);
        Employee pyrophore = addAvailable(PYROPHORE);
        givenExpiringReserve(FoodType.PLANT);

        assign();

        assertEquals(Post.FRESHNESS, pyrophore.getCurrentPost());
    }

    @Test
    void givenAnExpiringReserve_whenAssign_thenKeeperIsRecordedInAssignment() {
        Employee plantagenet = addAvailable(PLANTAGENET);
        givenExpiringReserve(FoodType.PLANT);

        assign();

        assertEquals(plantagenet.getName(), kitchenAssignment.freshnessKeeperFor(FoodType.PLANT));
    }

    @Test
    void givenEqualYields_whenAssign_thenFirstByNameKeepsItFresh() {
        addAvailable(ANOTHER_EMPLOYEE_NAME, PLANTAGENET);
        Employee firstByName = addAvailable(AN_EMPLOYEE_NAME, PLANTAGENET);
        givenExpiringReserve(FoodType.PLANT);

        assign();

        assertEquals(Post.FRESHNESS, firstByName.getCurrentPost());
    }

    @Test
    void givenOnlyZeroYieldEmployees_whenAssign_thenNobodyKeepsItFresh() {
        Employee menhir = addAvailable(MENHIR);
        givenExpiringReserve(FoodType.PLANT);

        assign();

        assertNull(menhir.getCurrentPost());
    }

    @Test
    void givenAnExpiringReserve_whenAssign_thenOnlyOneKeeperIsPosted() {
        addAvailable(AN_EMPLOYEE_NAME, PLANTAGENET);
        addAvailable(ANOTHER_EMPLOYEE_NAME, PLANTAGENET);
        givenExpiringReserve(FoodType.PLANT);

        assign();

        assertEquals(ONE_EMPLOYEE, available.size());
    }

    private void assign() {
        PantryStatus pantryStatus = new PantryStatus(false, expiringFoodTypes);
        new FreshnessDispatch(pantryStatus, kitchenAssignment).assign(available);
    }

    private Employee addAvailable(NonMetamorphableSpecies species) {
        return addAvailable(species.type().name(), species);
    }

    private Employee addAvailable(String staffName, NonMetamorphableSpecies species) {
        Employee employee = new Employee(staffName, species);
        available.add(employee);
        return employee;
    }

    private void givenExpiringReserve(FoodType foodType) {
        expiringFoodTypes.add(foodType);
    }
}
