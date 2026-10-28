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
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Shift;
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
    private static final String ORTIE = "Ortie";
    private static final String BOURRACHE = "Bourrache";
    private static final String BASALTAZAR = "Basaltazar";
    private static final String AQUARELLE = "Aquarelle";
    private static final String BRANN = "Brann";
    private static final String ALIQUA = "Aliqua";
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
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, ortie.getCurrentPost());
    }

    @Test
    void givenKitchenFirst_whenEstablishShift_thenEmployeeCooks() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, ortie.getCurrentPost());
    }

    @Test
    void givenKitchenFirst_whenEstablishShift_thenUnneededCookDoesHousekeeping() {
        hire(BOURRACHE, Species.PLANTAGENET);
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        hire(BASALTAZAR, Species.MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE, MENHIR_AMBIANCE);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);
        givenDemand(FoodType.MINERAL, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.HOUSEKEEPING, ortie.getCurrentPost());
    }

    @Test
    void givenHousekeepingFirst_whenEstablishShift_thenKitchenGetsWhatIsLeft() {
        hire(BOURRACHE, Species.PLANTAGENET);
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        hire(BASALTAZAR, Species.MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE, MENHIR_AMBIANCE);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);
        givenDemand(FoodType.MINERAL, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.KITCHEN, ortie.getCurrentPost());
    }

    @Test
    void givenNoNeed_whenEstablishShift_thenEveryoneRests() {
        hire(ORTIE, Species.PLANTAGENET);
        hire(BASALTAZAR, Species.MENHIR);

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(List.of(BASALTAZAR, ORTIE), shift.resting());
    }

    @Test
    void givenTwoHousekeepersForOneAmbiance_whenEstablishShift_thenOneRests() {
        hire(BOURRACHE, Species.PLANTAGENET);
        hire(ORTIE, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        Shift shift = establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(ONE_EMPLOYEE, shift.resting().size());
    }

    @Test
    void givenACoveredReserve_whenEstablishShift_thenExtraCookRests() {
        hire(ORTIE, Species.PLANTAGENET);
        hire(AQUARELLE, Species.ONDIN);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(ONE_EMPLOYEE, shift.resting().size());
    }

    @Test
    void givenUnstaffableAmbiance_whenEstablishShift_thenNextAmbianceIsStaffed() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenOccupiedAmbiances(MENHIR_AMBIANCE, PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, ortie.getCurrentPost());
    }

    @Test
    void givenTwoCompatibleEmployees_whenEstablishShift_thenFirstByNameDoesHousekeeping() {
        hire(ORTIE, Species.PLANTAGENET);
        Employee bourrache = hire(BOURRACHE, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, bourrache.getCurrentPost());
    }

    @Test
    void givenACompatibleEmployee_whenEstablishShift_thenAmbianceIsCleaned() {
        hire(ORTIE, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        verify(rooms).clean(PLANTAGENET_AMBIANCE);
    }

    @Test
    void givenNoCompatibleEmployee_whenEstablishShift_thenNothingIsCleaned() {
        hire(BASALTAZAR, Species.MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        verify(rooms, never()).clean(any());
    }

    @Test
    void givenTwoCandidates_whenEstablishShift_thenBestYieldCooks() {
        hire(ALIQUA, Species.QUIDAM);
        Employee brann = hire(BRANN, Species.PYROPHORE);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, brann.getCurrentPost());
    }

    @Test
    void givenEqualYields_whenEstablishShift_thenFirstByNameCooks() {
        hire(ORTIE, Species.PLANTAGENET);
        Employee bourrache = hire(BOURRACHE, Species.PLANTAGENET);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, bourrache.getCurrentPost());
    }

    @Test
    void givenDemandAboveOneYield_whenEstablishShift_thenCooksAreAddedUntilCovered() {
        hire(BOURRACHE, Species.PLANTAGENET);
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_ABOVE_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, ortie.getCurrentPost());
    }

    @Test
    void givenOnlyZeroYieldEmployees_whenEstablishShift_thenNobodyCooks() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertNull(ortie.getCurrentPost());
    }

    @Test
    void givenMeatAndMineralDemands_whenEstablishShift_thenMenhirCooksMeat() {
        hire(ORTIE, Species.PLANTAGENET);
        Employee basaltazar = hire(BASALTAZAR, Species.MENHIR);
        givenDemand(FoodType.MEAT, A_MEAT_DEMAND);
        givenDemand(FoodType.PLANT, A_PLANT_DEMAND);
        givenDemand(FoodType.MINERAL, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(FoodType.MEAT, basaltazar.getCurrentFoodType());
    }

    @Test
    void givenHalfOrMoreExpires_whenEstablishShift_thenFreshnessFirst() {
        givenHalfOrMoreExpiring();

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(FreshnessPolicy.FRESHNESS_FIRST, shift.freshnessPolicy());
    }

    @Test
    void givenLessThanHalfExpires_whenEstablishShift_thenServiceFirst() {
        givenLessThanHalfExpiring();

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(FreshnessPolicy.SERVICE_FIRST, shift.freshnessPolicy());
    }

    @Test
    void givenFreshnessFirst_whenEstablishShift_thenKeeperIsPostedBeforeCooks() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenHalfOrMoreExpiring();
        givenExpiringReserve(FoodType.PLANT);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.FRESHNESS, ortie.getCurrentPost());
    }

    @Test
    void givenServiceFirst_whenEstablishShift_thenCooksArePostedBeforeKeeper() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenLessThanHalfExpiring();
        givenExpiringReserve(FoodType.PLANT);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, ortie.getCurrentPost());
    }

    @Test
    void givenAnExpiringReserve_whenEstablishShift_thenLowestYieldKeepsItFresh() {
        hire(ORTIE, Species.PLANTAGENET);
        Employee brann = hire(BRANN, Species.PYROPHORE);
        givenExpiringReserve(FoodType.PLANT);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.FRESHNESS, brann.getCurrentPost());
    }

    @Test
    void givenEqualYields_whenEstablishShift_thenFirstByNameKeepsItFresh() {
        hire(ORTIE, Species.PLANTAGENET);
        Employee bourrache = hire(BOURRACHE, Species.PLANTAGENET);
        givenExpiringReserve(FoodType.PLANT);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.FRESHNESS, bourrache.getCurrentPost());
    }

    @Test
    void givenOnlyZeroYieldEmployees_whenEstablishShift_thenNobodyKeepsItFresh() {
        Employee basaltazar = hire(BASALTAZAR, Species.MENHIR);
        givenExpiringReserve(FoodType.PLANT);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertNull(basaltazar.getCurrentPost());
    }

    @Test
    void givenAnExpiringReserve_whenEstablishShift_thenOnlyOneKeeperIsPosted() {
        hire(BOURRACHE, Species.PLANTAGENET);
        hire(ORTIE, Species.PLANTAGENET);
        givenExpiringReserve(FoodType.PLANT);

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(ONE_EMPLOYEE, shift.resting().size());
    }

    @Test
    void givenAnExhaustedEmployee_whenEstablishShift_thenIsListedExhausted() {
        hireExhausted(ORTIE);

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(List.of(ORTIE), shift.exhausted());
    }

    @Test
    void givenAnExhaustedEmployee_whenEstablishShift_thenGetsNoPost() {
        hireExhausted(ORTIE);
        givenDemand(FoodType.PLANT, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        verify(exhaustedEmployee, never()).assignPost(any(), any());
    }

    private Shift establishShift(StaffingPolicy policy) {
        return dispatcher.establishShift(policy, staff, rooms, pantry, travellers, A_NIGHT);
    }

    private Employee hire(String staffName, Species species) {
        staff.addEmployee(staffName, species);
        return staff.getLast();
    }

    private void hireExhausted(String staffName) {
        when(exhaustedEmployee.isExhausted()).thenReturn(true);
        when(exhaustedEmployee.getName()).thenReturn(staffName);
        staff.add(exhaustedEmployee);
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
