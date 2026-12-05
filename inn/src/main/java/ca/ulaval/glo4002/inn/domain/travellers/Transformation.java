package ca.ulaval.glo4002.inn.domain.travellers;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;

public record Transformation(
        ExistenceNumber existenceNumber,
        SpeciesType previousForm,
        SpeciesType targetForm,
        ExistenceNumber copiedFrom,
        RoomNumber previousRoom,
        RoomNumber newRoom,
        TransformationOutcome outcome,
        SpeciesType resultingForm,
        ExistenceNumber resultingCopiedFrom) {
}
