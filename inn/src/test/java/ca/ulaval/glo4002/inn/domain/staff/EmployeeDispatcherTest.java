package ca.ulaval.glo4002.inn.domain.staff;

import java.util.List;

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

    private Staff staff;
    private EmployeeDispatcher dispatcher;

    @BeforeEach
    void setUp() {
        staff = new Staff();
        dispatcher = new EmployeeDispatcher();
    }

    @Test
    void givenHousekeepingFirst_whenEstablishShift_thenHousekeepingTakesTheEmployeeBeforeTheKitchen() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);
        givenDemands(NO_DEMAND, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET, NO_DEMAND);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, ortie.getCurrentPost());
    }

    @Test
    void givenKitchenFirst_whenEstablishShift_thenKitchenTakesTheEmployeeBeforeHousekeeping() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);
        givenDemands(NO_DEMAND, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET, NO_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, ortie.getCurrentPost());
    }

    @Test
    void givenKitchenFirst_whenEstablishShift_thenEmployeeTheKitchenDoesNotNeedGoesToHousekeeping() {
        hire(BOURRACHE, Species.PLANTAGENET);
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        hire(BASALTAZAR, Species.MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE, MENHIR_AMBIANCE);
        givenDemands(NO_DEMAND, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.HOUSEKEEPING, ortie.getCurrentPost());
    }

    @Test
    void givenHousekeepingFirst_whenEstablishShift_thenKitchenWorksWithWhatHousekeepingLeft() {
        hire(BOURRACHE, Species.PLANTAGENET);
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        hire(BASALTAZAR, Species.MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE, MENHIR_AMBIANCE);
        givenDemands(NO_DEMAND, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.KITCHEN, ortie.getCurrentPost());
    }

    @Test
    void givenNoDemandAndNoOccupiedRoom_whenEstablishShift_thenEveryoneIsResting() {
        hire(ORTIE, Species.PLANTAGENET);
        hire(BASALTAZAR, Species.MENHIR);

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(List.of(BASALTAZAR, ORTIE), shift.resting());
    }

    @Test
    void givenTwoEmployeesForOneAmbiance_whenEstablishShift_thenOnlyOneHousekeeperIsRetained() {
        hire(BOURRACHE, Species.PLANTAGENET);
        hire(ORTIE, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        Shift shift = establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(ONE_EMPLOYEE, shift.resting().size());
    }

    @Test
    void givenACoveredReserve_whenEstablishShift_thenNoOtherCookIsRetained() {
        hire(ORTIE, Species.PLANTAGENET);
        hire(AQUARELLE, Species.ONDIN);
        givenDemands(NO_DEMAND, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET, NO_DEMAND);

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(ONE_EMPLOYEE, shift.resting().size());
    }

    @Test
    void givenAnAmbianceWithoutCompatibleEmployee_whenEstablishShift_thenTheNextAmbianceStillGetsItsHousekeeper() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenOccupiedAmbiances(MENHIR_AMBIANCE, PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, ortie.getCurrentPost());
    }

    @Test
    void givenTwoCompatibleEmployees_whenEstablishShift_thenTheFirstByNameDoesTheHousekeeping() {
        hire(ORTIE, Species.PLANTAGENET);
        Employee bourrache = hire(BOURRACHE, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        assertEquals(Post.HOUSEKEEPING, bourrache.getCurrentPost());
    }

    @Test
    void givenACompatibleEmployee_whenEstablishShift_thenRoomsOfTheAmbianceAreCleaned() {
        hire(ORTIE, Species.PLANTAGENET);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        verify(rooms).clean(PLANTAGENET_AMBIANCE);
    }

    @Test
    void givenNoCompatibleEmployee_whenEstablishShift_thenRoomsOfTheAmbianceAreNotCleaned() {
        hire(BASALTAZAR, Species.MENHIR);
        givenOccupiedAmbiances(PLANTAGENET_AMBIANCE);

        establishShift(StaffingPolicy.HOUSEKEEPING_FIRST);

        verify(rooms, never()).clean(any());
    }

    @Test
    void givenTwoCandidates_whenEstablishShift_thenTheReserveTakesTheBestYield() {
        hire(ALIQUA, Species.QUIDAM);
        Employee brann = hire(BRANN, Species.PYROPHORE);
        givenDemands(A_MEAT_DEMAND, NO_DEMAND, NO_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, brann.getCurrentPost());
    }

    @Test
    void givenEqualYields_whenEstablishShift_thenTheFirstByNameCooks() {
        hire(ORTIE, Species.PLANTAGENET);
        Employee bourrache = hire(BOURRACHE, Species.PLANTAGENET);
        givenDemands(NO_DEMAND, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET, NO_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, bourrache.getCurrentPost());
    }

    @Test
    void givenDemandAboveOneYield_whenEstablishShift_thenCooksAreAddedUntilDemandIsCovered() {
        hire(BOURRACHE, Species.PLANTAGENET);
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenDemands(NO_DEMAND, PLANT_DEMAND_ABOVE_ONE_PLANTAGENET, NO_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, ortie.getCurrentPost());
    }

    @Test
    void givenOnlyZeroYieldEmployees_whenEstablishShift_thenTheReserveGetsNoCook() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        givenDemands(A_MEAT_DEMAND, NO_DEMAND, NO_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertNull(ortie.getCurrentPost());
    }

    @Test
    void givenMeatAndMineralDemands_whenEstablishShift_thenTheMenhirCooksMeatBecauseMeatIsStaffedFirst() {
        hire(ORTIE, Species.PLANTAGENET);
        Employee basaltazar = hire(BASALTAZAR, Species.MENHIR);
        givenDemands(A_MEAT_DEMAND, A_PLANT_DEMAND, MINERAL_DEMAND_COVERED_BY_ONE_MENHIR);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(FoodType.MEAT, basaltazar.getCurrentFoodType());
    }

    @Test
    void givenHalfOrMoreExpires_whenEstablishShift_thenFreshnessIsServedFirst() {
        when(pantry.halfOrMoreExpires(A_NIGHT)).thenReturn(true);

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(FreshnessPolicy.FRESHNESS_FIRST, shift.freshnessPolicy());
    }

    @Test
    void givenLessThanHalfExpires_whenEstablishShift_thenServiceIsServedFirst() {
        when(pantry.halfOrMoreExpires(A_NIGHT)).thenReturn(false);

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(FreshnessPolicy.SERVICE_FIRST, shift.freshnessPolicy());
    }

    @Test
    void givenFreshnessFirst_whenEstablishShift_thenTheKeeperIsPostedBeforeTheCooks() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        when(pantry.halfOrMoreExpires(A_NIGHT)).thenReturn(true);
        givenExpiringReserve(FoodType.PLANT);
        givenDemands(NO_DEMAND, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET, NO_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.FRESHNESS, ortie.getCurrentPost());
    }

    @Test
    void givenServiceFirst_whenEstablishShift_thenTheCooksArePostedBeforeTheKeeper() {
        Employee ortie = hire(ORTIE, Species.PLANTAGENET);
        when(pantry.halfOrMoreExpires(A_NIGHT)).thenReturn(false);
        givenExpiringReserve(FoodType.PLANT);
        givenDemands(NO_DEMAND, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET, NO_DEMAND);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.KITCHEN, ortie.getCurrentPost());
    }

    @Test
    void givenAnExpiringReserve_whenEstablishShift_thenTheLowestEligibleYieldKeepsItFresh() {
        hire(ORTIE, Species.PLANTAGENET);
        Employee brann = hire(BRANN, Species.PYROPHORE);
        givenExpiringReserve(FoodType.PLANT);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.FRESHNESS, brann.getCurrentPost());
    }

    @Test
    void givenEqualYields_whenEstablishShift_thenTheFirstByNameKeepsItFresh() {
        hire(ORTIE, Species.PLANTAGENET);
        Employee bourrache = hire(BOURRACHE, Species.PLANTAGENET);
        givenExpiringReserve(FoodType.PLANT);

        establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(Post.FRESHNESS, bourrache.getCurrentPost());
    }

    @Test
    void givenOnlyZeroYieldEmployees_whenEstablishShift_thenNoKeeperIsPosted() {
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
    void givenAnExhaustedEmployee_whenEstablishShift_thenHeIsListedExhaustedInsteadOfAssigned() {
        when(exhaustedEmployee.isExhausted()).thenReturn(true);
        when(exhaustedEmployee.getName()).thenReturn(ORTIE);
        staff.add(exhaustedEmployee);
        givenDemands(NO_DEMAND, PLANT_DEMAND_COVERED_BY_ONE_PLANTAGENET, NO_DEMAND);

        Shift shift = establishShift(StaffingPolicy.KITCHEN_FIRST);

        assertEquals(List.of(ORTIE), shift.exhausted());
        verify(exhaustedEmployee, never()).assignPost(any(), any());
    }

    private Shift establishShift(StaffingPolicy policy) {
        return dispatcher.establishShift(policy, staff, rooms, pantry, travellers, A_NIGHT);
    }

    private Employee hire(String staffName, Species species) {
        staff.addEmployee(staffName, species);
        return staff.getLast();
    }

    private void givenOccupiedAmbiances(Ambiance... ambiances) {
        when(rooms.occupiedAmbiancesByLowestRoomNumber()).thenReturn(List.of(ambiances));
    }

    private void givenDemands(int meatDemand, int plantDemand, int mineralDemand) {
        when(travellers.demandFor(FoodType.MEAT)).thenReturn(meatDemand);
        when(travellers.demandFor(FoodType.PLANT)).thenReturn(plantDemand);
        when(travellers.demandFor(FoodType.MINERAL)).thenReturn(mineralDemand);
    }

    private void givenExpiringReserve(FoodType expiringFoodType) {
        when(pantry.hasExpiringReserveAt(FoodType.MEAT, A_NIGHT)).thenReturn(expiringFoodType == FoodType.MEAT);
        when(pantry.hasExpiringReserveAt(FoodType.PLANT, A_NIGHT)).thenReturn(expiringFoodType == FoodType.PLANT);
        when(pantry.hasExpiringReserveAt(FoodType.MINERAL, A_NIGHT))
                .thenReturn(expiringFoodType == FoodType.MINERAL);
    }
}
