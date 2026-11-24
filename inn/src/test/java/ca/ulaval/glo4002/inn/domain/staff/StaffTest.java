package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.NonMetamorphableSpecies;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingStatus;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.OccupiedAmbiance;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.PantryStatus;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.HouseKeepingFirstStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.KitchenFirstStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffTest {

    private static final int A_NIGHT = 6;
    private static final String A_NAME = "Ortie";
    private static final String AN_EMPLOYEE_NAME = "A";
    private static final String ANOTHER_EMPLOYEE_NAME = "B";
    private static final String AN_EXHAUSTED_EMPLOYEE = "Exhausted";
    private static final SpeciesFactory SPECIES_FACTORY = new SpeciesFactory(new DietFactory());
    private static final NonMetamorphableSpecies PLANTAGENET = SPECIES_FACTORY.createStaffSpecies("PLANTAGENET");
    private static final NonMetamorphableSpecies MENHIR = SPECIES_FACTORY.createStaffSpecies("MENHIR");
    private static final NonMetamorphableSpecies A_SPECIES = PLANTAGENET;
    private static final NonMetamorphableSpecies ANOTHER_SPECIES = MENHIR;
    private static final Requirements PLANTAGENET_REQUIREMENTS = new Requirements(
            Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT
    );
    private static final Requirements MENHIR_REQUIREMENTS = new Requirements(
            Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD
    );
    private static final int ONE_EMPLOYEE = 1;
    private static final int NO_DEMAND = 0;
    private static final int PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET = 10;
    private static final int MINERAL_DEMAND_COVERED_BY_ONE_MENHIR = 12;
    private static final int NO_PRESENT_OCCUPANT = 0;
    private static final PantryStatus NOTHING_EXPIRES = new PantryStatus(false, EnumSet.noneOf(FoodType.class));
    private static final StaffingStrategy HOUSEKEEPING_FIRST = new HouseKeepingFirstStrategy();
    private static final StaffingStrategy KITCHEN_FIRST = new KitchenFirstStrategy();

    @Mock
    private Rooms rooms;
    @Mock
    private Pantry pantry;
    @Mock
    private Travellers travellers;
    @Mock
    private Employee exhaustedEmployee;

    private final List<OccupiedAmbiance> occupiedAmbiances = new ArrayList<>();
    private final Map<FoodType, Integer> demands = new EnumMap<>(FoodType.class);

    private Staff staff;

    @BeforeEach
    void setUp() {
        givenStaff(new Staff());
    }

    @Test
    void givenANameAlreadyUsed_whenHire_thenTheSecondHireIsIgnored() {
        staff.hire(A_NAME, A_SPECIES);

        staff.hire(A_NAME, ANOTHER_SPECIES);

        assertEquals(ONE_EMPLOYEE, staff.getEmployees().size());
    }

    @Test
    void givenHousekeepingFirst_whenEstablishShift_thenEmployeeDoesHousekeeping() {
        Employee plantagenet = hire(PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, plantagenet.getCurrentPost());
    }

    @Test
    void givenKitchenFirst_whenEstablishShift_thenEmployeeCooks() {
        Employee plantagenet = hire(PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, plantagenet.getCurrentPost());
    }

    @Test
    void givenKitchenFirst_whenEstablishShift_thenUnneededCookDoesHousekeeping() {
        hire(AN_EMPLOYEE_NAME, PLANTAGENET);
        Employee plantagenet = hire(ANOTHER_EMPLOYEE_NAME, PLANTAGENET);
        hire(MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS, MENHIR_REQUIREMENTS);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);
        givenDemand(FoodType.MINERAL, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(KITCHEN_FIRST);

        assertEquals(Post.HOUSEKEEPING, plantagenet.getCurrentPost());
    }

    @Test
    void givenHousekeepingFirst_whenEstablishShift_thenKitchenGetsWhatIsLeft() {
        hire(AN_EMPLOYEE_NAME, PLANTAGENET);
        Employee plantagenet = hire(ANOTHER_EMPLOYEE_NAME, PLANTAGENET);
        hire(MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS, MENHIR_REQUIREMENTS);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);
        givenDemand(FoodType.MINERAL, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(HOUSEKEEPING_FIRST);

        assertEquals(Post.KITCHEN, plantagenet.getCurrentPost());
    }

    @Test
    void givenTwoCompatibleEmployees_whenEstablishShift_thenFirstByNameDoesHousekeeping() {
        hire(ANOTHER_EMPLOYEE_NAME, PLANTAGENET);
        Employee firstByName = hire(AN_EMPLOYEE_NAME, PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_REQUIREMENTS);

        establishShift(HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, firstByName.getCurrentPost());
    }

    @Test
    void givenNoNeed_whenEstablishShift_thenEveryoneRestsSortedByName() {
        hire(ANOTHER_EMPLOYEE_NAME, PLANTAGENET);
        hire(AN_EMPLOYEE_NAME, MENHIR);

        establishShift(KITCHEN_FIRST);

        ShiftSummary shiftSummary = staff.getCurrentShift();
        assertEquals(List.of(AN_EMPLOYEE_NAME, ANOTHER_EMPLOYEE_NAME), shiftSummary.resting());
    }

    @Test
    void givenAnExhaustedEmployee_whenEstablishShift_thenIsListedExhausted() {
        hireExhausted();

        establishShift(KITCHEN_FIRST);

        ShiftSummary shiftSummary = staff.getCurrentShift();
        assertEquals(List.of(AN_EXHAUSTED_EMPLOYEE), shiftSummary.exhausted());
    }

    @Test
    void givenAnExhaustedEmployee_whenEstablishShift_thenGetsNoPost() {
        hireExhausted();
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(KITCHEN_FIRST);

        verify(exhaustedEmployee, never()).assignPost(any(), any());
    }

    private void establishShift(StaffingStrategy strategy) {
        when(rooms.statusAt(A_NIGHT)).thenReturn(new HousekeepingStatus(occupiedAmbiances));
        when(pantry.statusAt(A_NIGHT)).thenReturn(NOTHING_EXPIRES);
        when(travellers.demandFor(any(), eq(A_NIGHT)))
                .thenAnswer(invocation -> demands.getOrDefault(invocation.getArgument(0), NO_DEMAND));
        staff.establishShift(strategy, travellers, A_NIGHT);
    }

    private void givenStaff(Staff newStaff) {
        staff = newStaff;
        staff.addWorkplace(rooms);
        staff.addWorkplace(pantry);
    }

    private Employee hire(NonMetamorphableSpecies species) {
        return hire(species.type().name(), species);
    }

    private Employee hire(String staffName, NonMetamorphableSpecies species) {
        staff.hire(staffName, species);
        return staff.getEmployees().getLast();
    }

    private void hireExhausted() {
        when(exhaustedEmployee.isExhausted()).thenReturn(true);
        when(exhaustedEmployee.getName()).thenReturn(AN_EXHAUSTED_EMPLOYEE);
        givenStaff(new Staff(List.of(exhaustedEmployee)));
    }

    private void givenOccupiedAmbiances(Requirements... requirements) {
        for (Requirements requirement : requirements) {
            occupiedAmbiances.add(new OccupiedAmbiance(requirement, List.of(), NO_PRESENT_OCCUPANT));
        }
    }

    private void givenDemand(FoodType foodType, int demand) {
        demands.put(foodType, demand);
    }
}
