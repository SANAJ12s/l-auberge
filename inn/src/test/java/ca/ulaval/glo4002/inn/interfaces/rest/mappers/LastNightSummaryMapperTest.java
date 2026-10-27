package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.FreshnessPolicy;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ReserveSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Shift;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.staff.StaffingPolicy;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.HousekeepingResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ReserveResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ShiftResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class LastNightSummaryMapperTest {

    private static final int A_NIGHT = 7;
    private static final StaffingPolicy A_STAFFING_POLICY = StaffingPolicy.HOUSEKEEPING_FIRST;
    private static final FreshnessPolicy A_FRESHNESS_POLICY = FreshnessPolicy.SERVICE_FIRST;
    private static final Species A_REQUIRED_SPECIES = Species.MENHIR;
    private static final int A_ROOM_NUMBER = 4;
    private static final int SOME_OCCUPANTS = 3;
    private static final String A_HOUSEKEEPER = "Basaltazar";
    private static final FoodType A_FOOD_TYPE = FoodType.MEAT;
    private static final int A_DEMAND = 12;
    private static final String A_COOK = "Brann";
    private static final int A_CAPACITY = 10;
    private static final int A_STOCK_AT_SERVICE_TIME = 40;
    private static final String A_RESTING_EMPLOYEE = "Aquarelle";
    private static final String AN_EXHAUSTED_EMPLOYEE = "Aliqua";

    private final LastNightSummaryMapper mapper = new LastNightSummaryMapper();

    @Test
    void whenToResponse_thenShiftIsMappedFromTheSummary() {
        HouseKeeper houseKeeper = new HouseKeeper(List.of(A_REQUIRED_SPECIES), List.of(new RoomNumber(A_ROOM_NUMBER)),
                SOME_OCCUPANTS, A_HOUSEKEEPER);
        ReserveSummary reserve = new ReserveSummary(A_FOOD_TYPE, A_DEMAND, List.of(A_COOK), A_CAPACITY, null,
                A_STOCK_AT_SERVICE_TIME);
        Shift shift = new Shift(A_STAFFING_POLICY, A_FRESHNESS_POLICY, List.of(houseKeeper), List.of(reserve),
                List.of(A_RESTING_EMPLOYEE), List.of(AN_EXHAUSTED_EMPLOYEE));
        LastNightSummary summary = new LastNightSummary(A_NIGHT, new Servings(), new Departures(), shift);

        ShiftResponse response = mapper.toResponse(summary).shift;

        assertEquals(A_STAFFING_POLICY.name(), response.staffingPolicy);
        assertEquals(A_FRESHNESS_POLICY.name(), response.freshnessPolicy);
        HousekeepingResponse housekeeping = response.housekeeping.getFirst();
        assertEquals(List.of(A_REQUIRED_SPECIES.name()), housekeeping.staffSpeciesRequired);
        assertEquals(List.of(A_ROOM_NUMBER), housekeeping.roomNumbers);
        assertEquals(SOME_OCCUPANTS, housekeeping.occupants);
        assertEquals(A_HOUSEKEEPER, housekeeping.staffName);
        ReserveResponse reserveResponse = response.reserves.getFirst();
        assertEquals(A_FOOD_TYPE.name(), reserveResponse.foodType);
        assertEquals(A_DEMAND, reserveResponse.demand);
        assertEquals(List.of(A_COOK), reserveResponse.cooks);
        assertEquals(A_CAPACITY, reserveResponse.capacity);
        assertNull(reserveResponse.freshnessKeeper);
        assertEquals(A_STOCK_AT_SERVICE_TIME, reserveResponse.stockAtServiceTime);
        assertEquals(List.of(A_RESTING_EMPLOYEE), response.resting);
        assertEquals(List.of(AN_EXHAUSTED_EMPLOYEE), response.exhausted);
    }
}
