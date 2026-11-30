package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.species.SpeciesFactory;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.diet.DietFactory;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;

class MetamorphSelectionTest {

    private static final String EARLIER_NAME = "Ari";
    private static final String LATER_NAME = "Zia";
    private static final String EARLIER_EXISTENCE_NUMBER = "EX-100";
    private static final String LATER_EXISTENCE_NUMBER = "EX-90";
    private static final String OTHER_EXISTENCE_NUMBER = "EX-01";
    private static final int LIGHT_MASS_KG = 60;
    private static final int HEAVY_MASS_KG = 150;
    private static final int RESERVATION_NIGHT = 1;
    private static final int ARRIVAL_AND_DEPARTURE_NIGHT = RESERVATION_NIGHT + 1;
    private static final int ONE_NIGHT = 1;
    private static final RoomNumber ROOM_NUMBER = new RoomNumber(1);
    private static final MetamorphTarget NATURAL_TARGET = new MetamorphTarget(SpeciesType.METAMORPH, null);

    private final SpeciesFactory speciesFactory = new SpeciesFactory(new DietFactory());

    @Test
    void givenDifferentMasses_whenSelectingTarget_thenHeaviestTravellerWins() {
        Traveller lighter = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, SpeciesType.QUIDAM, LIGHT_MASS_KG,
                Status.ACTIVE);
        Traveller heavier = traveller(LATER_EXISTENCE_NUMBER, LATER_NAME, SpeciesType.MENHIR, HEAVY_MASS_KG,
                Status.ACTIVE);
        Travellers travellers = new Travellers(List.of(lighter, heavier));

        assertEquals(new MetamorphTarget(SpeciesType.MENHIR, heavier.getExistenceNumber()),
                travellers.selectMetamorphTarget());
    }

    @Test
    void givenEqualMasses_whenSelectingTarget_thenNameAndExistenceNumberBreakTies() {
        Traveller earlier = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, SpeciesType.MENHIR, HEAVY_MASS_KG,
                Status.ACTIVE);
        Traveller sameName = traveller(LATER_EXISTENCE_NUMBER, EARLIER_NAME, SpeciesType.QUIDAM, HEAVY_MASS_KG,
                Status.ACTIVE);
        Traveller laterName = traveller(OTHER_EXISTENCE_NUMBER, LATER_NAME, SpeciesType.PYROPHORE, HEAVY_MASS_KG,
                Status.ACTIVE);
        Travellers travellers = new Travellers(List.of(laterName, sameName, earlier));

        assertEquals(new MetamorphTarget(SpeciesType.MENHIR, earlier.getExistenceNumber()),
                travellers.selectMetamorphTarget());
    }

    @Test
    void givenBookedEndedAndRefusedTravellers_whenSelectingTarget_thenNaturalFormIsSelected() {
        Traveller booked = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, SpeciesType.MENHIR, HEAVY_MASS_KG,
                Status.BOOKED);
        Traveller ended = traveller(LATER_EXISTENCE_NUMBER, EARLIER_NAME, SpeciesType.QUIDAM, HEAVY_MASS_KG,
                Status.ENDED);
        Traveller refused = traveller(OTHER_EXISTENCE_NUMBER, LATER_NAME, SpeciesType.PYROPHORE, HEAVY_MASS_KG,
                Status.REFUSED);
        Travellers travellers = new Travellers(List.of(booked, ended, refused));

        assertEquals(NATURAL_TARGET, travellers.selectMetamorphTarget());
    }

    @Test
    void givenMetamorphAlreadyInAnotherForm_whenSelectingTarget_thenMetamorphCannotBeCopied() {
        Traveller metamorph = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, SpeciesType.METAMORPH, HEAVY_MASS_KG,
                Status.ACTIVE);
        metamorph.getSpecies()
                .metamorphInto(speciesFactory.createSpecies(SpeciesType.MENHIR)
                        .formToCopy(new ExistenceNumber("EX-02")));
        Traveller lighterQuidam = traveller(OTHER_EXISTENCE_NUMBER, LATER_NAME, SpeciesType.QUIDAM, LIGHT_MASS_KG,
                Status.ACTIVE);
        Travellers travellers = new Travellers(List.of(metamorph, lighterQuidam));

        assertEquals(new MetamorphTarget(SpeciesType.QUIDAM, lighterQuidam.getExistenceNumber()),
                travellers.selectMetamorphTarget());
    }

    @Test
    void givenTravellerWhoArrivesAndDepartsTonight_whenSelectingTargetAfterCheckin_thenTravellerIsEligible() {
        Traveller arrival = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, SpeciesType.MENHIR, HEAVY_MASS_KG,
                Status.BOOKED);
        Travellers travellers = new Travellers(List.of(arrival));
        travellers.checkinWaitingTravellers(ARRIVAL_AND_DEPARTURE_NIGHT, mock(Rooms.class), new FactLog());

        assertEquals(new MetamorphTarget(SpeciesType.MENHIR, arrival.getExistenceNumber()),
                travellers.selectMetamorphTarget());
    }

    @Test
    void givenSeveralTravellers_whenOrderingMetamorphs_thenOnlyActiveMetamorphsAreOrderedByNameAndExistenceNumber() {
        Traveller earlier = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, SpeciesType.METAMORPH, LIGHT_MASS_KG,
                Status.ACTIVE);
        Traveller sameName = traveller(LATER_EXISTENCE_NUMBER, EARLIER_NAME, SpeciesType.METAMORPH, HEAVY_MASS_KG,
                Status.ACTIVE);
        Traveller laterName = traveller(OTHER_EXISTENCE_NUMBER, LATER_NAME, SpeciesType.METAMORPH, HEAVY_MASS_KG,
                Status.ACTIVE);
        Traveller booked = traveller("EX-02", EARLIER_NAME, SpeciesType.METAMORPH, LIGHT_MASS_KG, Status.BOOKED);
        Traveller ordinary = traveller("EX-03", EARLIER_NAME, SpeciesType.MENHIR, HEAVY_MASS_KG, Status.ACTIVE);
        Travellers travellers = new Travellers(List.of(laterName, sameName, earlier, booked, ordinary));

        assertEquals(List.of(earlier, sameName, laterName), travellers.presentMetamorphsInOrder());
    }

    private Traveller traveller(String number, String name, SpeciesType speciesType, int massKg, Status status) {
        Traveller traveller = new Traveller(new ExistenceNumber(number), name,
                speciesFactory.createSpecies(speciesType),
                massKg, HomeDimension.SALARIA);
        StayRefusal refusal = status == Status.REFUSED ? StayRefusal.NO_COMPATIBLE_ROOM : null;
        traveller.addStay(new Stay(status, RESERVATION_NIGHT, RoomPackage.COMFORT, ONE_NIGHT, ROOM_NUMBER, refusal));
        return traveller;
    }
}
