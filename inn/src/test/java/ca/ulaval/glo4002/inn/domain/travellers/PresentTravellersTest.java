package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.List;

import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.species.Quidam;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Reservation;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.ActiveState;
import ca.ulaval.glo4002.inn.domain.travellers.stays.states.EndedState;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PresentTravellersTest {

    private static final int A_RESERVATION_NIGHT = 4;
    private static final int A_STAY_DURATION = 3;
    private static final RoomPackage A_ROOM_PACKAGE = RoomPackage.COMFORT;
    private static final RoomNumber A_ROOM_NUMBER = new RoomNumber(1);
    private static final int A_MASS_KG = 100;

    @Test
    void givenActiveBookedEndedAndRefusedStays_whenPresentOrderByRoomPackage_thenOnlyTheActiveTravellerIsReturned() {
        Reservation reservation = aReservationIn(A_ROOM_PACKAGE);
        Traveller active = aTravellerWith("EX-0001-A", "Actia", anActiveStayIn(A_ROOM_PACKAGE));
        Traveller booked = aTravellerWith("EX-0002-B", "Bookia", Stay.booked(reservation, A_ROOM_NUMBER));
        Traveller ended = aTravellerWith("EX-0003-E", "Endora",
                new Stay(reservation, new EndedState(reservation.period()), A_ROOM_NUMBER));
        Traveller refused = aTravellerWith("EX-0004-R", "Refia",
                Stay.refused(reservation, StayRefusal.NO_COMPATIBLE_ROOM));
        TravellerRegistry registry = new TravellerRegistry(List.of(booked, ended, refused, active));

        List<Traveller> presentTravellers = registry.presentOrderByRoomPackage();

        assertEquals(List.of(active), presentTravellers);
    }

    @Test
    void givenActiveTravellers_whenPresentOrderByRoomPackage_thenTheyAreOrderedByPackageNameAndExistenceNumber() {
        Traveller modest = aTravellerWith("EX-0001-M", "Aliqua", anActiveStayIn(RoomPackage.MODEST));
        Traveller comfortWithLaterNumber = aTravellerWith("EX-0003-C", "Aliqua", anActiveStayIn(RoomPackage.COMFORT));
        Traveller comfortWithEarlierNumber = aTravellerWith("EX-0002-C", "Aliqua",
                anActiveStayIn(RoomPackage.COMFORT));
        Traveller comfortWithLaterName = aTravellerWith("EX-0000-C", "Zeta", anActiveStayIn(RoomPackage.COMFORT));
        Traveller royal = aTravellerWith("EX-0009-R", "Zeta", anActiveStayIn(RoomPackage.ROYAL));
        TravellerRegistry registry = new TravellerRegistry(
                List.of(modest, comfortWithLaterNumber, comfortWithLaterName, royal, comfortWithEarlierNumber));

        List<Traveller> presentTravellers = registry.presentOrderByRoomPackage();

        assertEquals(List.of(royal, comfortWithEarlierNumber, comfortWithLaterNumber, comfortWithLaterName, modest),
                presentTravellers);
    }

    private Reservation aReservationIn(RoomPackage roomPackage) {
        return new Reservation(A_RESERVATION_NIGHT, roomPackage, A_STAY_DURATION, false);
    }

    private Stay anActiveStayIn(RoomPackage roomPackage) {
        Reservation reservation = aReservationIn(roomPackage);
        return new Stay(reservation, new ActiveState(reservation.period()), A_ROOM_NUMBER);
    }

    private Traveller aTravellerWith(String existenceNumber, String name, Stay stay) {
        Traveller traveller = new Traveller(new ExistenceNumber(existenceNumber), name, new Quidam(), A_MASS_KG,
                HomeDimension.SALARIA);
        traveller.addStay(stay);
        return traveller;
    }
}
