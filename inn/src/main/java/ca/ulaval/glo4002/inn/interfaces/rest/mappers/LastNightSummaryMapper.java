package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Shift;
import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.DepartureResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.HousekeepingResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.LastNightResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ReserveResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ServingResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ShiftResponse;

public class LastNightSummaryMapper {

    public LastNightResponse toResponse(LastNightSummary nightSummary) {
        List<ServingResponse> servings = nightSummary.servings()
                .stream()
                .map(serving -> new ServingResponse(
                        serving.existenceNumber().value(),
                        serving.foodType().name(),
                        serving.required(),
                        serving.received()))
                .toList();

        List<DepartureResponse> departures = nightSummary.departures()
                .stream()
                .map(departure -> new DepartureResponse(
                        departure.existenceNumber().value(),
                        departure.cause().name()))
                .toList();

        return new LastNightResponse(
                nightSummary.night(),
                servings,
                departures,
                toResponse(nightSummary.shift()));
    }

    private ShiftResponse toResponse(Shift shift) {
        List<HousekeepingResponse> housekeeping = shift.houseKeeping()
                .stream()
                .map(houseKeeper -> new HousekeepingResponse(
                        houseKeeper.staffSpeciesRequired().stream().map(Enum::name).toList(),
                        houseKeeper.roomNumbers().stream().map(roomNumber -> roomNumber.roomNumber()).toList(),
                        houseKeeper.occupants(),
                        houseKeeper.staffName()))
                .toList();

        List<ReserveResponse> reserves = shift.reserves()
                .stream()
                .map(reserve -> new ReserveResponse(
                        reserve.foodType().name(),
                        reserve.demand(),
                        reserve.cooks(),
                        reserve.capacity(),
                        reserve.freshnessKeeper(),
                        reserve.stockAtServiceTime()))
                .toList();

        return new ShiftResponse(
                shift.staffingPolicy() == null ? null : shift.staffingPolicy().name(),
                shift.freshnessPolicy() == null ? null : shift.freshnessPolicy().name(),
                housekeeping,
                reserves,
                shift.resting(),
                shift.exhausted());
    }
}
