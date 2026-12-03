package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.LodgingOffice;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.rejections.RejectedRooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Atmosphere;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Gravity;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Requirements;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Temperature;
import ca.ulaval.glo4002.inn.domain.species.Menhir;
import ca.ulaval.glo4002.inn.domain.species.Metamorph;
import ca.ulaval.glo4002.inn.domain.species.Quidam;
import ca.ulaval.glo4002.inn.domain.species.Species;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.diet.LithovoreDiet;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class NightlyMetamorphosisRehousingTest {

    private static final Requirements QUIDAM_AMBIANCE = new Requirements(Atmosphere.STANDARD, Gravity.NORMAL,
            Temperature.TEMPERATE);
    private static final Requirements MENHIR_AMBIANCE = new Requirements(Atmosphere.STANDARD, Gravity.HEAVY,
            Temperature.COLD);
    private static final int BOOKING_NIGHT = 0;
    private static final int TONIGHT = BOOKING_NIGHT + 1;
    private static final int THREE_NIGHTS = 3;
    private static final int METAMORPH_MASS_KG = 60;
    private static final int MODEL_MASS_KG = 150;
    private static final boolean PRIVATE_ROOM = true;
    private static final boolean SHARED_ROOM = false;

    private final NightlyMetamorphosis nightlyMetamorphosis = new NightlyMetamorphosis();
    private final TravellerRegistry travellerRegistry = new TravellerRegistry();
    private Dormitory dormitory;
    private LodgingOffice lodgingOffice;

    @Test
    void givenOneFreeCompatiblePlace_whenPerform_thenFirstMetamorphByNameThenNumberTakesItAndOthersAreBlocked() {
        givenRooms(new Room(new RoomNumber(1), QUIDAM_AMBIANCE, 3), new Room(new RoomNumber(2), MENHIR_AMBIANCE, 2));
        book("Roc", "EX-90", new Menhir(), MODEL_MASS_KG, SHARED_ROOM);
        book("Bero", "EX-01", new Metamorph(), METAMORPH_MASS_KG, SHARED_ROOM);
        book("Alma", "EX-12", new Metamorph(), METAMORPH_MASS_KG, SHARED_ROOM);
        book("Alma", "EX-11", new Metamorph(), METAMORPH_MASS_KG, SHARED_ROOM);
        checkInTonight();

        nightlyMetamorphosis.perform(travellerRegistry, dormitory);

        assertThat(nightlyMetamorphosis.summarizeMetamorphoses().getAll())
                .extracting(transformation -> transformation.existenceNumber().value(), Transformation::outcome,
                        transformation -> transformation.newRoom().roomNumber())
                .containsExactly(
                        tuple("EX-11", TransformationOutcome.MOVED, 2),
                        tuple("EX-12", TransformationOutcome.BLOCKED, 1),
                        tuple("EX-01", TransformationOutcome.BLOCKED, 1));
    }

    @Test
    void givenAPrivateMetamorph_whenPerform_thenItMovesOnlyToAnEmptyRoomWhichItHoldsEntirely() {
        Room privateRoomLeft = new Room(new RoomNumber(1), QUIDAM_AMBIANCE, 2);
        givenRooms(privateRoomLeft, new Room(new RoomNumber(5), QUIDAM_AMBIANCE, 3),
                new Room(new RoomNumber(2), MENHIR_AMBIANCE, 2), new Room(new RoomNumber(3), MENHIR_AMBIANCE, 2));
        book("Alma", "EX-11", new Metamorph(), METAMORPH_MASS_KG, PRIVATE_ROOM);
        book("Bero", "EX-12", new Metamorph(), METAMORPH_MASS_KG, SHARED_ROOM);
        book("Ciel", "EX-13", new Metamorph(), METAMORPH_MASS_KG, SHARED_ROOM);
        book("Roc", "EX-90", new Menhir(), MODEL_MASS_KG, SHARED_ROOM);
        checkInTonight();

        nightlyMetamorphosis.perform(travellerRegistry, dormitory);

        assertThat(nightlyMetamorphosis.summarizeMetamorphoses().getAll())
                .extracting(transformation -> transformation.existenceNumber().value(), Transformation::outcome,
                        transformation -> transformation.newRoom().roomNumber())
                .containsExactly(
                        tuple("EX-11", TransformationOutcome.MOVED, 3),
                        tuple("EX-12", TransformationOutcome.MOVED, 2),
                        tuple("EX-13", TransformationOutcome.BLOCKED, 5));
        assertThat(privateRoomLeft.isEmpty()).isTrue();
    }

    @Test
    void givenNoActiveModelAndTheOnlyNaturalRoomHeldByABooking_whenPerform_thenReturnIsBlockedAndStateIsKept() {
        givenRooms(new Room(new RoomNumber(1), QUIDAM_AMBIANCE, 1), new Room(new RoomNumber(2), MENHIR_AMBIANCE, 1));
        Metamorph metamorph = new Metamorph();
        ExistenceNumber previousModel = new ExistenceNumber("EX-77");
        metamorph.imitate(new Menhir(), previousModel);
        Traveller traveller = book("Alma", "EX-11", metamorph, METAMORPH_MASS_KG, SHARED_ROOM);
        bookForTomorrow("Quin", "EX-40", new Quidam(), MODEL_MASS_KG);
        checkInTonight();

        nightlyMetamorphosis.perform(travellerRegistry, dormitory);

        Transformation transformation = nightlyMetamorphosis.summarizeMetamorphoses().getAll().getFirst();
        assertThat(transformation.targetForm()).isEqualTo(SpeciesType.METAMORPH);
        assertThat(transformation.copiedFrom()).isNull();
        assertThat(transformation.outcome()).isEqualTo(TransformationOutcome.BLOCKED);
        assertThat(metamorph.currentForm()).isEqualTo(SpeciesType.MENHIR);
        assertThat(metamorph.copiedFrom()).isEqualTo(previousModel);
        assertThat(metamorph.mealFor(1).diet()).isEqualTo(new LithovoreDiet());
        assertThat(traveller.getCurrentRoomNumber()).isEqualTo(new RoomNumber(2));
    }

    private void givenRooms(Room... rooms) {
        dormitory = new Dormitory(List.of(rooms));
        lodgingOffice = new LodgingOffice(dormitory, new RejectedRooms());
    }

    private Traveller book(String name, String existenceNumber, Species species, int massKg, boolean privateRoom) {
        Traveller traveller = new Traveller(new ExistenceNumber(existenceNumber), name, species, massKg,
                HomeDimension.SALARIA);
        travellerRegistry.createTraveller(traveller);
        lodgingOffice.requestAStay(BOOKING_NIGHT, traveller, RoomPackage.COMFORT, THREE_NIGHTS, privateRoom);
        return traveller;
    }

    private void bookForTomorrow(String name, String existenceNumber, Species species, int massKg) {
        Traveller traveller = new Traveller(new ExistenceNumber(existenceNumber), name, species, massKg,
                HomeDimension.SALARIA);
        travellerRegistry.createTraveller(traveller);
        lodgingOffice.requestAStay(TONIGHT, traveller, RoomPackage.COMFORT, THREE_NIGHTS, SHARED_ROOM);
    }

    private void checkInTonight() {
        travellerRegistry.checkinWaitingTravellers(TONIGHT, dormitory, new FactLog());
    }
}
