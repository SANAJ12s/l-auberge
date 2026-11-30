package ca.ulaval.glo4002.inn.domain.travellers;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.species.Form;

public record Transformation(
        ExistenceNumber existenceNumber,
        Form previousForm,
        Form targetForm,
        ExistenceNumber copiedFrom,
        RoomNumber previousRoom,
        RoomNumber newRoom,
        TransformationOutcome outcome) {
}
