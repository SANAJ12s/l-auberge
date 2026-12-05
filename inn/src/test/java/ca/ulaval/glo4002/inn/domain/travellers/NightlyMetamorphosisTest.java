package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.species.Menhir;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.Pyrophore;
import ca.ulaval.glo4002.inn.domain.species.Quidam;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Reservation;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RoomPackage;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.ActiveState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.BookedState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.EndedState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.RefusedState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.StayState;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class NightlyMetamorphosisTest {

    private static final String EARLIER_NAME = "Ari";
    private static final String LATER_NAME = "Zia";
    private static final String METAMORPH_NAME = "Mo";
    private static final ExistenceNumber METAMORPH_EXISTENCE_NUMBER = new ExistenceNumber("EX-50");
    private static final ExistenceNumber OTHER_METAMORPH_EXISTENCE_NUMBER = new ExistenceNumber("EX-51");
    private static final ExistenceNumber EARLIER_EXISTENCE_NUMBER = new ExistenceNumber("EX-100");
    private static final ExistenceNumber LATER_EXISTENCE_NUMBER = new ExistenceNumber("EX-90");
    private static final ExistenceNumber OTHER_EXISTENCE_NUMBER = new ExistenceNumber("EX-01");
    private static final int LIGHT_MASS_KG = 60;
    private static final int HEAVY_MASS_KG = 150;
    private static final int RESERVATION_NIGHT = 1;
    private static final int ARRIVAL_NIGHT = RESERVATION_NIGHT + 1;
    private static final int ONE_NIGHT = 1;
    private static final RoomNumber ROOM_NUMBER = new RoomNumber(1);
    private static final RoomNumber OTHER_ROOM_NUMBER = new RoomNumber(2);
    private static final Reservation RESERVATION = new Reservation(RESERVATION_NIGHT, RoomPackage.COMFORT, ONE_NIGHT,
            false);
    private static final StayState ACTIVE = new ActiveState(RESERVATION.period());
    private static final StayState BOOKED = new BookedState(RESERVATION.period());
    private static final StayState ENDED = new EndedState(RESERVATION.period());
    private static final StayState REFUSED = new RefusedState(StayRefusal.NO_COMPATIBLE_ROOM);

    private final NightlyMetamorphosis nightlyMetamorphosis = new NightlyMetamorphosis();
    private Dormitory dormitory;
    private Metamorph metamorph;
    private Traveller metamorphTraveller;
    private TransformationSummary summary;

    @BeforeEach
    void setUp() {
        dormitory = mock(Dormitory.class);
        metamorph = new Metamorph();
        metamorphTraveller = traveller(METAMORPH_EXISTENCE_NUMBER, METAMORPH_NAME, metamorph, LIGHT_MASS_KG, ACTIVE);
    }

    @Test
    void givenDifferentMasses_whenPerform_thenHeaviestTravellerIsTheModel() {
        Traveller lighter = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Quidam(), LIGHT_MASS_KG, ACTIVE);
        Traveller heavier = traveller(LATER_EXISTENCE_NUMBER, LATER_NAME, new Menhir(), HEAVY_MASS_KG, ACTIVE);

        summary = nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, lighter, heavier)),
                dormitory);

        assertEquals(heavier.getExistenceNumber(), metamorphosisOf(metamorphTraveller).copiedFrom());
    }

    @Test
    void givenEqualMasses_whenPerform_thenEarliestNameIsTheModel() {
        Traveller earlier = traveller(LATER_EXISTENCE_NUMBER, EARLIER_NAME, new Menhir(), HEAVY_MASS_KG, ACTIVE);
        Traveller later = traveller(OTHER_EXISTENCE_NUMBER, LATER_NAME, new Pyrophore(), HEAVY_MASS_KG, ACTIVE);

        summary = nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, later, earlier)),
                dormitory);

        assertEquals(earlier.getExistenceNumber(), metamorphosisOf(metamorphTraveller).copiedFrom());
    }

    @Test
    void givenEqualMassesAndNames_whenPerform_thenSmallestExistenceNumberIsTheModel() {
        Traveller smaller = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Menhir(), HEAVY_MASS_KG, ACTIVE);
        Traveller bigger = traveller(LATER_EXISTENCE_NUMBER, EARLIER_NAME, new Quidam(), HEAVY_MASS_KG, ACTIVE);

        summary = nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, bigger, smaller)),
                dormitory);

        assertEquals(smaller.getExistenceNumber(), metamorphosisOf(metamorphTraveller).copiedFrom());
    }

    @Test
    void givenNoPresentModel_whenPerform_thenTargetIsTheNaturalForm() {
        Traveller booked = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Menhir(), HEAVY_MASS_KG, BOOKED);
        Traveller ended = traveller(LATER_EXISTENCE_NUMBER, EARLIER_NAME, new Quidam(), HEAVY_MASS_KG, ENDED);
        Traveller refused = traveller(OTHER_EXISTENCE_NUMBER, LATER_NAME, new Pyrophore(), HEAVY_MASS_KG, REFUSED);

        summary = nightlyMetamorphosis.perform(
                new TravellerRegistry(List.of(metamorphTraveller, booked, ended, refused)), dormitory);

        assertEquals(SpeciesType.METAMORPH, metamorphosisOf(metamorphTraveller).targetForm());
    }

    @Test
    void givenNoPresentModel_whenPerform_thenNobodyIsCopied() {
        summary = nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller)), dormitory);

        assertNull(metamorphosisOf(metamorphTraveller).copiedFrom());
    }

    @Test
    void givenAHeavierMetamorphInAnotherForm_whenPerform_thenItIsNotTheModel() {
        Metamorph heavyMetamorph = new Metamorph();
        heavyMetamorph.imitate(new Menhir(), OTHER_EXISTENCE_NUMBER);
        Traveller heavy = traveller(OTHER_METAMORPH_EXISTENCE_NUMBER, EARLIER_NAME, heavyMetamorph, HEAVY_MASS_KG,
                ACTIVE);
        Traveller quidam = traveller(LATER_EXISTENCE_NUMBER, LATER_NAME, new Quidam(), LIGHT_MASS_KG, ACTIVE);

        summary = nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, heavy, quidam)),
                dormitory);

        assertEquals(quidam.getExistenceNumber(), metamorphosisOf(metamorphTraveller).copiedFrom());
    }

    @Test
    void givenATravellerArrivingTonight_whenPerformAfterCheckin_thenTravellerIsTheModel() {
        Traveller arrival = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Menhir(), HEAVY_MASS_KG, BOOKED);
        TravellerRegistry travellerRegistry = new TravellerRegistry(List.of(metamorphTraveller, arrival));
        travellerRegistry.checkinWaitingTravellers(ARRIVAL_NIGHT, dormitory, new FactLog());

        summary = nightlyMetamorphosis.perform(travellerRegistry, dormitory);

        assertEquals(arrival.getExistenceNumber(), metamorphosisOf(metamorphTraveller).copiedFrom());
    }

    @Test
    void givenOrdinaryTravellers_whenPerform_thenOnlyMetamorphsAreRecorded() {
        Traveller quidam = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Quidam(), HEAVY_MASS_KG, ACTIVE);
        Traveller menhir = traveller(LATER_EXISTENCE_NUMBER, LATER_NAME, new Menhir(), HEAVY_MASS_KG, ACTIVE);

        summary = nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, quidam, menhir)),
                dormitory);

        assertEquals(List.of(METAMORPH_EXISTENCE_NUMBER), recordedExistenceNumbers());
    }

    @Test
    void givenSeveralMetamorphs_whenPerform_thenTheyAreTransformedInNameOrder() {
        Traveller later = traveller(OTHER_METAMORPH_EXISTENCE_NUMBER, LATER_NAME, new Metamorph(), LIGHT_MASS_KG,
                ACTIVE);
        Traveller earlier = traveller(METAMORPH_EXISTENCE_NUMBER, EARLIER_NAME, new Metamorph(), LIGHT_MASS_KG,
                ACTIVE);

        summary = nightlyMetamorphosis.perform(new TravellerRegistry(List.of(later, earlier)), dormitory);

        assertEquals(List.of(METAMORPH_EXISTENCE_NUMBER, OTHER_METAMORPH_EXISTENCE_NUMBER),
                recordedExistenceNumbers());
    }

    @Test
    void givenASuitableRoom_whenPerform_thenMetamorphTakesTheModelForm() {
        givenRehousingSucceeds();
        Traveller menhir = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Menhir(), HEAVY_MASS_KG, ACTIVE);

        nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, menhir)), dormitory);

        assertEquals(SpeciesType.MENHIR, metamorph.currentForm());
    }

    @Test
    void givenASuitableRoom_whenPerform_thenMetamorphMovesToThatRoom() {
        givenRehousingSucceeds();
        Traveller menhir = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Menhir(), HEAVY_MASS_KG, ACTIVE);

        nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, menhir)), dormitory);

        assertEquals(OTHER_ROOM_NUMBER, metamorphTraveller.getCurrentRoomNumber());
    }

    @Test
    void givenASuitableRoom_whenPerform_thenTransformationIsMoved() {
        givenRehousingSucceeds();
        Traveller menhir = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Menhir(), HEAVY_MASS_KG, ACTIVE);

        summary = nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, menhir)), dormitory);

        assertEquals(TransformationOutcome.MOVED, metamorphosisOf(metamorphTraveller).outcome());
    }

    @Test
    void givenNoSuitableRoom_whenPerform_thenMetamorphKeepsItsForm() {
        Traveller menhir = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Menhir(), HEAVY_MASS_KG, ACTIVE);

        nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, menhir)), dormitory);

        assertEquals(SpeciesType.METAMORPH, metamorph.currentForm());
    }

    @Test
    void givenNoSuitableRoom_whenPerform_thenMetamorphStaysInItsRoom() {
        Traveller menhir = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Menhir(), HEAVY_MASS_KG, ACTIVE);

        nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, menhir)), dormitory);

        assertEquals(ROOM_NUMBER, metamorphTraveller.getCurrentRoomNumber());
    }

    @Test
    void givenNoSuitableRoom_whenPerform_thenTransformationIsBlocked() {
        Traveller menhir = traveller(EARLIER_EXISTENCE_NUMBER, EARLIER_NAME, new Menhir(), HEAVY_MASS_KG, ACTIVE);

        summary = nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller, menhir)), dormitory);

        assertEquals(TransformationOutcome.BLOCKED, metamorphosisOf(metamorphTraveller).outcome());
    }

    @Test
    void givenAMetamorphInAnotherFormAndNoModel_whenPerform_thenRevertsToItsNaturalForm() {
        givenRehousingSucceeds();
        metamorph.imitate(new Menhir(), OTHER_EXISTENCE_NUMBER);

        nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller)), dormitory);

        assertEquals(SpeciesType.METAMORPH, metamorph.currentForm());
    }

    @Test
    void givenImitatingMetamorphAndNoSuitableRoom_whenPerform_thenKeepsItsForm() {
        metamorph.imitate(new Menhir(), OTHER_EXISTENCE_NUMBER);

        nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller)), dormitory);

        assertEquals(SpeciesType.MENHIR, metamorph.currentForm());
    }

    @Test
    void givenAPreviousNight_whenPerform_thenOnlyTonightIsSummarized() {
        nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller)), dormitory);

        summary = nightlyMetamorphosis.perform(new TravellerRegistry(List.of(metamorphTraveller)), dormitory);

        assertEquals(List.of(METAMORPH_EXISTENCE_NUMBER), recordedExistenceNumbers());
    }

    private void givenRehousingSucceeds() {
        when(dormitory.rehouse(any(), any(), any())).thenReturn(OTHER_ROOM_NUMBER);
    }

    private Transformation metamorphosisOf(Traveller traveller) {
        return summary.findFor(traveller.getExistenceNumber());
    }

    private List<ExistenceNumber> recordedExistenceNumbers() {
        return summary.getAll()
                .stream()
                .map(Transformation::existenceNumber)
                .toList();
    }

    private Traveller traveller(ExistenceNumber existenceNumber, String name, Species species, int massKg,
            StayState state) {
        Traveller traveller = new Traveller(existenceNumber, name, species, massKg, HomeDimension.SALARIA);
        traveller.addStay(new Stay(RESERVATION, state, ROOM_NUMBER));
        return traveller;
    }
}
