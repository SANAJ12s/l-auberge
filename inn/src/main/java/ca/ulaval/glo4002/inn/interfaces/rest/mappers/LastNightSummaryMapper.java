package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.interfaces.rest.LastNightSummary;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.DepartureResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.LastNightResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ServingResponse;

public class LastNightSummaryMapper {

    public LastNightResponse toResponse(LastNightSummary nightSummary) {
        List<ServingResponse> servings = nightSummary.servings()
                .stream()
                .map(serving -> new ServingResponse(
                        serving.existenceNumber().existanceNumber(),
                        serving.foodType().name(),
                        serving.required(),
                        serving.received()))
                .toList();

        List<DepartureResponse> departures = nightSummary.departures()
                .stream()
                .map(departure -> new DepartureResponse(
                        departure.existenceNumber().existanceNumber(),
                        departure.cause().name()))
                .toList();

        return new LastNightResponse(
                nightSummary.night(),
                servings,
                departures);
    }
}
