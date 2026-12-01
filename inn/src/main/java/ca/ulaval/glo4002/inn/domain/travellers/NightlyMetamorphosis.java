package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;

public class NightlyMetamorphosis {

    private static final Comparator<Traveller> HEAVIEST_FIRST = Comparator
            .comparingInt(Traveller::getTravellerMassKg)
            .reversed()
            .thenComparing(Traveller::getTravellerName)
            .thenComparing(traveller -> traveller.getExistenceNumber().value());

    private TransformationSummary summary = new TransformationSummary();

    public void perform(Travellers travellers, Rooms rooms) {
        summary = new TransformationSummary();
        List<Traveller> present = travellers.presentInOrder();
        Traveller model = selectModel(present);

        for (Traveller traveller : present) {
            if (traveller.getSpecies() instanceof Metamorph metamorph) {
                transform(traveller, metamorph, model, rooms);
            }
        }
    }

    public TransformationSummary summarizeMetamorphoses() {
        return summary;
    }

    private Traveller selectModel(List<Traveller> present) {
        return present.stream()
                .filter(traveller -> !(traveller.getSpecies() instanceof Metamorph)) // 😭😭😭😭😭😭😭😭😭😭😭
                .min(HEAVIEST_FIRST)
                .orElse(null);
    }

    private void transform(Traveller traveller, Metamorph metamorph, Traveller model, Rooms rooms) {
        if (model == null) {
            revertToNaturalForm(traveller, metamorph, rooms);
        } else {
            imitate(traveller, metamorph, model, rooms);
        }
    }

    private void imitate(Traveller traveller, Metamorph metamorph, Traveller model, Rooms rooms) {
        SpeciesType previousForm = metamorph.currentForm();
        RoomNumber previousRoom = traveller.getCurrentRoomNumber();

        RoomNumber newRoom = traveller.moveToRoomSuitedTo(model.getSpecies(), rooms);
        if (newRoom != null) {
            metamorph.imitate(model.getSpecies(), model.getExistenceNumber());
        }

        summary.record(traveller.getExistenceNumber(), previousForm, model.getSpeciesType(),
                model.getExistenceNumber(), previousRoom, newRoom, metamorph);
    }

    private void revertToNaturalForm(Traveller traveller, Metamorph metamorph, Rooms rooms) {
        SpeciesType previousForm = metamorph.currentForm();
        RoomNumber previousRoom = traveller.getCurrentRoomNumber();

        RoomNumber newRoom = traveller.moveToRoomSuitedTo(metamorph.naturalForm(), rooms);
        if (newRoom != null) {
            metamorph.revertToNaturalForm();
        }

        summary.record(traveller.getExistenceNumber(), previousForm, metamorph.type(), null, previousRoom,
                newRoom, metamorph);
    }
}
