package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;

public class TransformationSummary {

    private final List<Transformation> transformations;

    public TransformationSummary() {
        this(List.of());
    }

    public TransformationSummary(List<Transformation> transformations) {
        this.transformations = new ArrayList<>(transformations);
    }

    public void record(ExistenceNumber existenceNumber, SpeciesType previousForm, SpeciesType targetForm,
            ExistenceNumber copiedFrom, RoomNumber previousRoom, RoomNumber newRoom, Metamorph result) {
        transformations.add(new Transformation(
                existenceNumber,
                previousForm,
                targetForm,
                copiedFrom,
                previousRoom,
                newRoom != null ? newRoom : previousRoom,
                outcomeOf(previousForm, targetForm, previousRoom, newRoom),
                result.currentForm(),
                result.copiedFrom()));
    }

    public List<Transformation> getAll() {
        return List.copyOf(transformations);
    }

    public Transformation findFor(ExistenceNumber existenceNumber) {
        return transformations.stream()
                .filter(transformation -> transformation.existenceNumber().equals(existenceNumber))
                .findFirst()
                .orElse(null);
    }

    private TransformationOutcome outcomeOf(
            SpeciesType previousForm, SpeciesType targetForm, RoomNumber previousRoom, RoomNumber newRoom) {
        if (newRoom == null) {
            return TransformationOutcome.BLOCKED;
        }
        if (targetForm == previousForm) {
            return TransformationOutcome.UNCHANGED;
        }
        if (newRoom.equals(previousRoom)) {
            return TransformationOutcome.STAYED;
        }
        return TransformationOutcome.MOVED;
    }
}
