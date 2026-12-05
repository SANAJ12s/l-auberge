package ca.ulaval.glo4002.inn.domain.staff;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.species.StaffSpecies;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.HousekeepingStatus;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.OccupiedAmbiance;
import ca.ulaval.glo4002.inn.domain.staff.dispatch.PantryStatus;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.HouseKeepingFirstStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.KitchenFirstStrategy;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingStrategy;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerRegistry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StaffMembersTest {

    private static final int A_NIGHT = 6;
    private static final String A_NAME = "Ortie";
    private static final String AN_EMPLOYEE_NAME = "A";
    private static final String ANOTHER_EMPLOYEE_NAME = "B";
    private static final String AN_EXHAUSTED_EMPLOYEE = "Exhausted";
    private static final SpeciesFactory SPECIES_FACTORY = new SpeciesFactory();
    private static final StaffSpecies PLANTAGENET = SPECIES_FACTORY.createStaffSpecies("PLANTAGENET");
    private static final StaffSpecies MENHIR = SPECIES_FACTORY.createStaffSpecies("MENHIR");
    private static final StaffSpecies A_SPECIES = PLANTAGENET;
    private static final StaffSpecies ANOTHER_SPECIES = MENHIR;
    private static final Requirements PLANTAGENET_REQUIREMENTS = new Requirements(
            Atmosphere.HUMID, Gravity.NORMAL, Temperature.HOT);
    private static final Requirements MENHIR_REQUIREMENTS = new Requirements(
            Atmosphere.STANDARD, Gravity.HEAVY, Temperature.COLD);
    private static final int ONE_EMPLOYEE = 1;
    private static final int NO_DEMAND = 0;
    private static final int PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET = 10;
    private static final int MINERAL_DEMAND_COVERED_BY_ONE_MENHIR = 12;
    private static final int NO_PRESENT_OCCUPANT = 0;
    private static final PantryStatus NOTHING_EXPIRES = new PantryStatus(false, EnumSet.noneOf(FoodType.class));
    private static final StaffingStrategy HOUSEKEEPING_FIRST = new HouseKeepingFirstStrategy();
    private static final StaffingStrategy KITCHEN_FIRST = new KitchenFirstStrategy();

    @Mock
    private Dormitory dormitory;
    @Mock
    private Pantry pantry;
    @Mock
    private TravellerRegistry travellerRegistry;
    @Mock
    private Employee exhaustedEmployee;

    private final List<OccupiedAmbiance> occupiedAmbiances = new ArrayList<>();
    private final Map<FoodType, Integer> demands = new EnumMap<>(FoodType.class);

    private StaffMembers staffMembers;

    @BeforeEach
    void setUp() {
        givenStaff(new StaffMembers());
    }

    @Test
    void givenANameAlreadyUsed_whenHire_thenTheSecondHireIsIgnored() {
        staffMembers.hire(A_NAME, A_SPECIES);

        staffMembers.hire(A_NAME, ANOTHER_SPECIES);

        assertEquals(ONE_EMPLOYEE, staffMembers.getEmployees().size());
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

        ShiftSummary shiftSummary = establishShift(KITCHEN_FIRST);

        assertEquals(List.of(AN_EMPLOYEE_NAME, ANOTHER_EMPLOYEE_NAME), shiftSummary.resting());
    }

    @Test
    void givenAnExhaustedEmployee_whenEstablishShift_thenIsListedExhausted() {
        hireExhausted();

        ShiftSummary shiftSummary = establishShift(KITCHEN_FIRST);

        assertEquals(List.of(AN_EXHAUSTED_EMPLOYEE), shiftSummary.exhausted());
    }

    @Test
    void givenAnExhaustedEmployee_whenEstablishShift_thenGetsNoPost() {
        hireExhausted();
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(KITCHEN_FIRST);

        verify(exhaustedEmployee, never()).assignPost(any(), any());
    }

    @Test
    void givenACopy_whenHiringInTheCopy_thenTheOriginalHasNoEmployee() {
        StaffMembers copy = staffMembers.copy();

        copy.hire(A_NAME, A_SPECIES);

        assertTrue(staffMembers.getEmployees().isEmpty());
    }

    private ShiftSummary establishShift(StaffingStrategy strategy) {
        when(dormitory.statusAt(A_NIGHT)).thenReturn(new HousekeepingStatus(occupiedAmbiances));
        when(pantry.statusAt(A_NIGHT)).thenReturn(NOTHING_EXPIRES);
        when(travellerRegistry.demandFor(any(), eq(A_NIGHT)))
                .thenAnswer(invocation -> demands.getOrDefault(invocation.getArgument(0), NO_DEMAND));
        return staffMembers.establishShift(strategy, dormitory, pantry, travellerRegistry, A_NIGHT);
    }

    private void givenStaff(StaffMembers newStaffMembers) {
        staffMembers = newStaffMembers;
    }

    private Employee hire(StaffSpecies species) {
        return hire(species.type().name(), species);
    }

    private Employee hire(String staffName, StaffSpecies species) {
        staffMembers.hire(staffName, species);
        return staffMembers.getEmployees().getLast();
    }

    private void hireExhausted() {
        when(exhaustedEmployee.isExhausted()).thenReturn(true);
        when(exhaustedEmployee.getName()).thenReturn(AN_EXHAUSTED_EMPLOYEE);
        givenStaff(new StaffMembers(List.of(exhaustedEmployee)));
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
