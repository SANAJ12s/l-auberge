package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ReserveSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.policy.kitchen.KitchenPolicyTypes;
import ca.ulaval.glo4002.inn.domain.staff.policy.staffing.StaffingPolicyTypes;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.HousekeepingResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ReserveResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ShiftResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LastNightSummaryMapperTest {

    private static final int A_NIGHT = 7;
    private static final StaffingPolicyTypes A_STAFFING_POLICY = StaffingPolicyTypes.HOUSEKEEPING_FIRST;
    private static final KitchenPolicyTypes A_FRESHNESS_POLICY = KitchenPolicyTypes.SERVICE_FIRST;
    private static final Species A_REQUIRED_SPECIES = Species.MENHIR;
    private static final int A_ROOM_NUMBER = 4;
    private static final int SOME_OCCUPANTS = 3;
    private static final String A_HOUSEKEEPER = "Basaltazar";
    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final int A_DEMAND = 12;
    private static final String A_COOK = "Brann";
    private static final int A_CAPACITY = 10;
    private static final String A_FRESHNESS_KEEPER = "Ortie";
    private static final int A_STOCK_AT_SERVICE_TIME = 40;
    private static final String A_RESTING_EMPLOYEE = "Aquarelle";
    private static final String AN_EXHAUSTED_EMPLOYEE = "Aliqua";
    private static final HouseKeeper A_HOUSEKEEPING_ENTRY = new HouseKeeper(List.of(A_REQUIRED_SPECIES),
            List.of(new RoomNumber(A_ROOM_NUMBER)), SOME_OCCUPANTS, A_HOUSEKEEPER);
    private static final ReserveSummary A_RESERVE = new ReserveSummary(A_FOOD_TYPE, A_DEMAND, List.of(A_COOK),
            A_CAPACITY, A_FRESHNESS_KEEPER, A_STOCK_AT_SERVICE_TIME);
    private static final ShiftSummary A_SHIFT_SUMMARY = new ShiftSummary(A_STAFFING_POLICY, A_FRESHNESS_POLICY,
            List.of(A_HOUSEKEEPING_ENTRY), List.of(A_RESTING_EMPLOYEE), List.of(AN_EXHAUSTED_EMPLOYEE));
    private static final LastNightSummary A_SUMMARY = new LastNightSummary(A_NIGHT, new Servings(),
            new Departures(), A_SHIFT_SUMMARY, List.of(A_RESERVE));

    private final LastNightSummaryMapper mapper = new LastNightSummaryMapper();

    @Test
    void whenToResponse_thenPoliciesAreMapped() {
        ShiftResponse response = toShiftResponse();

        assertEquals(A_STAFFING_POLICY.name(), response.staffingPolicy);
        assertEquals(A_FRESHNESS_POLICY.name(), response.freshnessPolicy);
    }

    @Test
    void whenToResponse_thenHousekeepingIsMapped() {
        HousekeepingResponse housekeeping = toShiftResponse().housekeeping.getFirst();

        assertEquals(List.of(A_REQUIRED_SPECIES.name()), housekeeping.staffSpeciesRequired);
        assertEquals(List.of(A_ROOM_NUMBER), housekeeping.roomNumbers);
        assertEquals(SOME_OCCUPANTS, housekeeping.occupants);
        assertEquals(A_HOUSEKEEPER, housekeeping.staffName);
    }

    @Test
    void whenToResponse_thenReservesAreMapped() {
        ReserveResponse reserve = toShiftResponse().reserves.getFirst();

        assertEquals(A_FOOD_TYPE.name(), reserve.foodType);
        assertEquals(A_DEMAND, reserve.demand);
        assertEquals(List.of(A_COOK), reserve.cooks);
        assertEquals(A_CAPACITY, reserve.capacity);
        assertEquals(A_FRESHNESS_KEEPER, reserve.freshnessKeeper);
        assertEquals(A_STOCK_AT_SERVICE_TIME, reserve.stockAtServiceTime);
    }

    @Test
    void whenToResponse_thenRestingEmployeesAreMapped() {
        ShiftResponse response = toShiftResponse();

        assertEquals(List.of(A_RESTING_EMPLOYEE), response.resting);
    }

    @Test
    void whenToResponse_thenExhaustedEmployeesAreMapped() {
        ShiftResponse response = toShiftResponse();

        assertEquals(List.of(AN_EXHAUSTED_EMPLOYEE), response.exhausted);
    }

    private ShiftResponse toShiftResponse() {
        return mapper.toResponse(A_SUMMARY).shift;
    }
}
