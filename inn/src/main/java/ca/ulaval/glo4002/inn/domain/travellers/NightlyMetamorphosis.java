package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;

public class NightlyMetamorphosis {

    private static final Comparator<Traveller> HEAVIEST_FIRST = Comparator
            .comparingInt(Traveller::getTravellerMassKg)
            .reversed()
            .thenComparing(Traveller::getTravellerName)
            .thenComparing(traveller -> traveller.getExistenceNumber().value());

    private final MetamorphFinder metamorphFinder = new MetamorphFinder();
    private TransformationSummary summary = new TransformationSummary();

    public void perform(TravellerRegistry travellerRegistry, Dormitory dormitory) {
        summary = new TransformationSummary();
        List<Traveller> present = travellerRegistry.presentInOrder();
        Traveller model = selectModel(present);

        metamorphFinder.findMetamorphs(present)
                .forEach((traveller, metamorph) -> transform(traveller, metamorph, model, dormitory));
    }

    public TransformationSummary summarizeMetamorphoses() {
        return summary;
    }

    private Traveller selectModel(List<Traveller> present) {
        return metamorphFinder.excludeMetamorphs(present)
                .stream()
                .min(HEAVIEST_FIRST)
                .orElse(null);
    }

    private void transform(Traveller traveller, Metamorph metamorph, Traveller model, Dormitory dormitory) {
        if (model == null) {
            revertToNaturalForm(traveller, metamorph, dormitory);
        } else {
            imitate(traveller, metamorph, model, dormitory);
        }
    }

    private void imitate(Traveller traveller, Metamorph metamorph, Traveller model, Dormitory dormitory) {
        SpeciesType previousForm = metamorph.currentForm();
        RoomNumber previousRoom = traveller.getCurrentRoomNumber();

        RoomNumber newRoom = traveller.moveToRoomSuitedTo(model.getSpecies(), dormitory);
        if (newRoom != null) {
            metamorph.imitate(model.getSpecies(), model.getExistenceNumber());
        }

        summary.record(traveller.getExistenceNumber(), previousForm, model.getSpeciesType(),
                model.getExistenceNumber(), previousRoom, newRoom, metamorph);
    }

    private void revertToNaturalForm(Traveller traveller, Metamorph metamorph, Dormitory dormitory) {
        SpeciesType previousForm = metamorph.currentForm();
        RoomNumber previousRoom = traveller.getCurrentRoomNumber();

        RoomNumber newRoom = traveller.moveToRoomSuitedTo(metamorph.naturalForm(), dormitory);
        if (newRoom != null) {
            metamorph.revertToNaturalForm();
        }

        summary.record(traveller.getExistenceNumber(), previousForm, metamorph.type(), null, previousRoom,
                newRoom, metamorph);
    }
}
