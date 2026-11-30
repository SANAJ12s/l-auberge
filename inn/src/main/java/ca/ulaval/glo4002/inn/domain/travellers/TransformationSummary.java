package ca.ulaval.glo4002.inn.domain.travellers;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.species.Form;

import java.util.ArrayList;
import java.util.List;

public class TransformationSummary {

    private final List<Transformation> transformations = new ArrayList<>();

    public void record(ExistenceNumber existenceNumber, Form previousForm, Form targetForm,
                       RoomNumber previousRoom, RoomNumber newRoom) {
        transformations.add(new Transformation(
                existenceNumber,
                previousForm,
                targetForm,
                targetForm.copiedFrom(),
                previousRoom,
                newRoom != null ? newRoom : previousRoom,
                outcomeOf(previousForm, targetForm, previousRoom, newRoom)));
    }

    public List<Transformation> getAll() {
        return List.copyOf(transformations);
    }

    private TransformationOutcome outcomeOf(
            Form previousForm, Form targetForm, RoomNumber previousRoom, RoomNumber newRoom
    ) {
        if (newRoom == null) {
            return TransformationOutcome.BLOCKED;
        }
        if (targetForm.equals(previousForm)) {
            return TransformationOutcome.UNCHANGED;
        }
        if (newRoom.equals(previousRoom)) {
            return TransformationOutcome.STAYED;
        }
        return TransformationOutcome.MOVED;
    }
}