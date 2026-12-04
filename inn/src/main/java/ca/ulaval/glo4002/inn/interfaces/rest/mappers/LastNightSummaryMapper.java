package ca.ulaval.glo4002.inn.interfaces.rest.mappers;

import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departure;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.KitchenSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.LastNightSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Serving;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ShiftSummary;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.staff.HouseKeeper;
import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.Transformation;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.DepartureResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.HousekeepingResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.LastNightResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ReserveResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ServingResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.ShiftResponse;
import ca.ulaval.glo4002.inn.interfaces.rest.dto.response.TransformationResponse;
import jakarta.inject.Inject;

public class LastNightSummaryMapper {

    private final SpeciesFactory speciesFactory;

    @Inject
    public LastNightSummaryMapper(SpeciesFactory speciesFactory) {
        this.speciesFactory = speciesFactory;
    }

    public LastNightResponse toResponse(LastNightSummary nightSummary) {
        return new LastNightResponse(
                nightSummary.night(),
                nightSummary.servingsSummary().getAllServings().stream().map(this::toServingResponse).toList(),
                nightSummary.departuresSummary().getAllDepartures().stream().map(this::toDepartureResponse).toList(),
                toShiftResponse(nightSummary.shiftSummary(), nightSummary.reserves()),
                nightSummary.transformations().getAll().stream().map(this::toTransformationResponse).toList());
    }

    private ServingResponse toServingResponse(Serving serving) {
        return new ServingResponse(
                serving.existenceNumber().value(),
                serving.foodType().name(),
                serving.required(),
                serving.received());
    }

    private DepartureResponse toDepartureResponse(Departure departure) {
        return new DepartureResponse(departure.existenceNumber().value(), departure.cause().name());
    }

    private ShiftResponse toShiftResponse(ShiftSummary shiftSummary, List<KitchenSummary> reserves) {
        return new ShiftResponse(
                nameOrNull(shiftSummary.staffingPolicy()),
                nameOrNull(shiftSummary.freshnessPolicy()),
                shiftSummary.houseKeeping().stream().map(this::toHousekeepingResponse).toList(),
                reserves.stream().map(this::toReserveResponse).toList(),
                shiftSummary.resting(),
                shiftSummary.exhausted());
    }

    private HousekeepingResponse toHousekeepingResponse(HouseKeeper houseKeeper) {
        return new HousekeepingResponse(
                speciesFactory.staffSpeciesSuitedTo(houseKeeper.requirements()).stream().map(Enum::name).toList(),
                houseKeeper.roomNumbers().stream().map(roomNumber -> roomNumber.roomNumber()).toList(),
                houseKeeper.occupants(),
                houseKeeper.staffName());
    }

    private ReserveResponse toReserveResponse(KitchenSummary reserve) {
        return new ReserveResponse(
                reserve.foodType().name(),
                reserve.demand(),
                reserve.cooks(),
                reserve.capacity(),
                reserve.freshnessKeeper(),
                reserve.stockAtServiceTime());
    }

    private TransformationResponse toTransformationResponse(Transformation transformation) {
        return new TransformationResponse(
                transformation.existenceNumber().value(),
                transformation.previousForm().name(),
                transformation.targetForm().name(),
                valueOrNull(transformation.copiedFrom()),
                transformation.previousRoom().roomNumber(),
                transformation.newRoom().roomNumber(),
                transformation.outcome().name());
    }

    private String nameOrNull(Enum<?> value) {
        return value == null ? null : value.name();
    }

    private String valueOrNull(ExistenceNumber existenceNumber) {
        return existenceNumber == null ? null : existenceNumber.value();
    }
}
