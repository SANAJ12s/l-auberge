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

import ca.ulaval.glo4002.inn.domain.lastNightSummary.FreshnessPolicy;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Ambiance;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeDispatcherTest {

    private static final int A_NIGHT = 6;
    private static final String AN_EMPLOYEE_NAME = "A";
    private static final String ANOTHER_EMPLOYEE_NAME = "B";
    private static final String AN_EXHAUSTED_EMPLOYEE = "Exhausted";
    private static final Ambiance PLANTAGENET_AMBIANCE = Species.PLANTAGENET.getSuitableAmbiance();
    private static final Ambiance MENHIR_AMBIANCE = Species.MENHIR.getSuitableAmbiance();
    private static final int NO_DEMAND = 0;
    private static final int A_MEAT_DEMAND = 6;
    private static final int A_PLANT_DEMAND = 4;
    private static final int PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET = 10;
    private static final int PLANT_DEMAND_ABOVE_ONE_PLANTAGENET = 12;
    private static final int MINERAL_DEMAND_COVERED_BY_ONE_MENHIR = 12;
    private static final int ONE_EMPLOYEE = 1;

    @Mock
    private Rooms rooms;
    @Mock
    private Pantry pantry;
    @Mock
    private Travellers travellers;
    @Mock
    private Employee exhaustedEmployee;

    private final List<Ambiance> occupiedAmbiances = new ArrayList<>();
    private final Map<FoodType, Integer> demands = new EnumMap<>(FoodType.class);
    private final Set<FoodType> expiringFoodTypes = EnumSet.noneOf(FoodType.class);

    private Staff staff;
    private EmployeeDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        staff = new Staff();
        dispatcher = new EmployeeDispatcher();
        when(rooms.occupiedAmbiancesByLowestRoomNumber()).thenReturn(occupiedAmbiances);
        when(travellers.demandFor(any()))
                .thenAnswer(invocation -> demands.getOrDefault(invocation.getArgument(0), NO_DEMAND));
        when(pantry.hasExpiringReserveAt(any(), eq(A_NIGHT)))
                .thenAnswer(invocation -> expiringFoodTypes.contains(invocation.getArgument(0)));
    }

    @Test
    void givenHousekeepingFirst_whenEstablishShift_thenEmployeeDoesHousekeeping() {
        Employee plantagenet = hire(Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, plantagenet.getCurrentPost());
    }

    @Test
    void givenKitchenFirst_whenEstablishShift_thenEmployeeCooks() {
        Employee plantagenet = hire(Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, plantagenet.getCurrentPost());
    }

    @Test
    void givenKitchenFirst_whenEstablishShift_thenUnneededCookDoesHousekeeping() {
        hire(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        Employee plantagenet = hire(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        hire(Species.MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE, MENHIR_AMBIANCE);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);
        givenDemand(FoodType.MINERAL, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.HOUSEKEEPING, plantagenet.getCurrentPost());
    }

    @Test
    void givenHousekeepingFirst_whenEstablishShift_thenKitchenGetsWhatIsLeft() {
        hire(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        Employee plantagenet = hire(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        hire(Species.MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE, MENHIR_AMBIANCE);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);
        givenDemand(FoodType.MINERAL, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.KITCHEN, plantagenet.getCurrentPost());
    }

    @Test
    void givenNoNeed_whenEstablishShift_thenEveryoneRestsSortedByName() {
        hire(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        hire(AN_EMPLOYEE_NAME, Species.MENHIR);

        ShiftSummary shiftSummary = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(List.of(AN_EMPLOYEE_NAME, ANOTHER_EMPLOYEE_NAME), shiftSummary.resting());
    }

    @Test
    void givenTwoHousekeepersForOneAmbiance_whenEstablishShift_thenOneRests() {
        hire(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        hire(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        ShiftSummary shiftSummary = establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(ONE_EMPLOYEE, shiftSummary.resting().size());
    }

    @Test
    void givenACoveredReserve_whenEstablishShift_thenExtraCookRests() {
        hire(Species.PLANTAGENET);
        hire(Species.MERFOLK);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        ShiftSummary shiftSummary = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(ONE_EMPLOYEE, shiftSummary.resting().size());
    }

    @Test
    void givenUnstaffableAmbiance_whenEstablishShift_thenNextAmbianceIsStaffed() {
        Employee plantagenet = hire(Species.PLANTAGENET);
        givenOccupiedAmbiances(MENHIR_AMBIANCE, PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, plantagenet.getCurrentPost());
    }

    @Test
    void givenTwoCompatibleEmployees_whenEstablishShift_thenFirstByNameDoesHousekeeping() {
        hire(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        Employee firstByName = hire(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, firstByName.getCurrentPost());
    }

    @Test
    void givenACompatibleEmployee_whenEstablishShift_thenAmbianceIsCleaned() {
        hire(Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        verify(rooms).clean(PLANTAGENET_AMBIANCE);
    }

    @Test
    void givenNoCompatibleEmployee_whenEstablishShift_thenNothingIsCleaned() {
        hire(Species.MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        verify(rooms, never()).clean(any());
    }

    @Test
    void givenTwoCandidates_whenEstablishShift_thenBestYieldCooks() {
        hire(Species.QUIDAM);
        Employee pyrophore = hire(Species.PYROPHORE);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, pyrophore.getCurrentPost());
    }

    @Test
    void givenEqualYields_whenEstablishShift_thenFirstByNameCooks() {
        hire(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        Employee firstByName = hire(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, firstByName.getCurrentPost());
    }

    @Test
    void givenDemandAboveOneYield_whenEstablishShift_thenCooksAreAddedUntilCovered() {
        hire(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        Employee plantagenet = hire(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_ABOVE_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, plantagenet.getCurrentPost());
    }

    @Test
    void givenOnlyZeroYieldEmployees_whenEstablishShift_thenNobodyCooks() {
        Employee plantagenet = hire(Species.PLANTAGENET);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertNull(plantagenet.getCurrentPost());
    }

    @Test
    void givenMeatAndMineralDemands_whenEstablishShift_thenMenhirCooksMeat() {
        hire(Species.PLANTAGENET);
        Employee menhir = hire(Species.MENHIR);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);
        givenDemand(FoodType.PLANT, A_PLANT_DEMAND);
        givenDemand(FoodType.MINERAL, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(FoodType.MEAT, menhir.getCurrentFoodType());
    }

    @Test
    void givenHalfOrMoreExpires_whenEstablishShift_thenFreshnessFirst() {
        givenHalfOrMoreExpiring();

        ShiftSummary shiftSummary = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(FreshnessPolicy.FRESHNESS_FIRST, shiftSummary.freshnessPolicy());
    }

    @Test
    void givenLessThanHalfExpires_whenEstablishShift_thenServiceFirst() {
        givenLessThanHalfExpiring();

        ShiftSummary shiftSummary = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(FreshnessPolicy.SERVICE_FIRST, shiftSummary.freshnessPolicy());
    }

    @Test
    void givenFreshnessFirst_whenEstablishShift_thenKeeperIsPostedBeforeCooks() {
        Employee plantagenet = hire(Species.PLANTAGENET);
        givenHalfOrMoreExpiring();
        givenExpiringReserve(FoodType.PLANT);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.FRESHNESS, plantagenet.getCurrentPost());
    }

    @Test
    void givenServiceFirst_whenEstablishShift_thenCooksArePostedBeforeKeeper() {
        Employee plantagenet = hire(Species.PLANTAGENET);
        givenLessThanHalfExpiring();
        givenExpiringReserve(FoodType.PLANT);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, plantagenet.getCurrentPost());
    }

    @Test
    void givenAnExpiringReserve_whenEstablishShift_thenLowestYieldKeepsItFresh() {
        hire(Species.PLANTAGENET);
        Employee pyrophore = hire(Species.PYROPHORE);
        givenExpiringReserve(FoodType.PLANT);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.FRESHNESS, pyrophore.getCurrentPost());
    }

    @Test
    void givenEqualYields_whenEstablishShift_thenFirstByNameKeepsItFresh() {
        hire(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        Employee firstByName = hire(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        givenExpiringReserve(FoodType.PLANT);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.FRESHNESS, firstByName.getCurrentPost());
    }

    @Test
    void givenOnlyZeroYieldEmployees_whenEstablishShift_thenNobodyKeepsItFresh() {
        Employee menhir = hire(Species.MENHIR);
        givenExpiringReserve(FoodType.PLANT);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertNull(menhir.getCurrentPost());
    }

    @Test
    void givenAnExpiringReserve_whenEstablishShift_thenOnlyOneKeeperIsPosted() {
        hire(AN_EMPLOYEE_NAME, Species.PLANTAGENET);
        hire(ANOTHER_EMPLOYEE_NAME, Species.PLANTAGENET);
        givenExpiringReserve(FoodType.PLANT);

        ShiftSummary shiftSummary = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(ONE_EMPLOYEE, shiftSummary.resting().size());
    }

    @Test
    void givenAnExhaustedEmployee_whenEstablishShift_thenIsListedExhausted() {
        hireExhausted();

        ShiftSummary shiftSummary = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(List.of(AN_EXHAUSTED_EMPLOYEE), shiftSummary.exhausted());
    }

    @Test
    void givenAnExhaustedEmployee_whenEstablishShift_thenGetsNoPost() {
        hireExhausted();
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        verify(exhaustedEmployee, never()).assignPost(any(), any());
    }

    private ShiftSummary establishShift(StaffingPolicy policy) {
        return dispatcher.establishShift(policy, staff, rooms, pantry, travellers, A_NIGHT);
    }

    private Employee hire(Species species) {
        return hire(species.name(), species);
    }

    private Employee hire(String staffName, Species species) {
        staff.addEmployee(staffName, species);
        return staff.getAllEmployees().getLast();
    }

    private void hireExhausted() {
        when(exhaustedEmployee.isExhausted()).thenReturn(true);
        when(exhaustedEmployee.getName()).thenReturn(AN_EXHAUSTED_EMPLOYEE);
        staff.addEmployee(exhaustedEmployee.getName(), exhaustedEmployee.getSpecies());
    }

    private void givenOccupiedAmbiances(Ambiance... ambiances) {
        occupiedAmbiances.addAll(List.of(ambiances));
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
