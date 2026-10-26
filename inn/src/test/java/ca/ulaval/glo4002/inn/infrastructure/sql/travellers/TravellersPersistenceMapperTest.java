package ca.ulaval.glo4002.inn.infrastructure.sql.travellers;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.RoomNumber;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.ExistanceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.HomeDimension;
import ca.ulaval.glo4002.inn.domain.travellers.Species;
import ca.ulaval.glo4002.inn.domain.travellers.Traveller;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerMassKg;
import ca.ulaval.glo4002.inn.domain.travellers.TravellerName;
import ca.ulaval.glo4002.inn.domain.travellers.Travellers;
import ca.ulaval.glo4002.inn.domain.travellers.stays.FirstNight;
import ca.ulaval.glo4002.inn.domain.travellers.stays.LastNight;
import ca.ulaval.glo4002.inn.domain.travellers.stays.RefusalReason;
import ca.ulaval.glo4002.inn.domain.travellers.stays.ReservedAtNight;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayDuration;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TravellersPersistenceMapperTest {

    private static final ExistanceNumber AN_EXISTANCE_NUMBER = new ExistanceNumber("EX-1");
    private static final ExistanceNumber ANOTHER_EXISTANCE_NUMBER = new ExistanceNumber("EX-2");
    private static final TravellerName A_TRAVELLER_NAME = new TravellerName("Alice");
    private static final TravellerName ANOTHER_TRAVELLER_NAME = new TravellerName("Bob");
    private static final TravellerMassKg A_MASS = new TravellerMassKg(70);
    private static final TravellerMassKg ANOTHER_MASS = new TravellerMassKg(55);
    private static final TravellerRow A_TRAVELLER_ROW = new TravellerRow(AN_EXISTANCE_NUMBER.existanceNumber(),
            A_TRAVELLER_NAME.travellerName(), Species.QUIDAM.name(), A_MASS.massKg(), HomeDimension.SALARIA.name());
    private static final TravellerRow ANOTHER_TRAVELLER_ROW = new TravellerRow(
            ANOTHER_EXISTANCE_NUMBER.existanceNumber(), ANOTHER_TRAVELLER_NAME.travellerName(), Species.ONDIN.name(),
            ANOTHER_MASS.massKg(), HomeDimension.NIMBE.name());
    private static final List<TravellerRow> TRAVELLER_ROWS = List.of(A_TRAVELLER_ROW, ANOTHER_TRAVELLER_ROW);
    private static final StayRow AN_ENDED_EARLY_STAY_ROW = new StayRow(AN_EXISTANCE_NUMBER.existanceNumber(),
            Status.ACTIVE.name(), 1, RoomPackage.ROYAL.name(), 5, 7, 2, 3, null, 600f);
    private static final StayRow A_REFUSED_STAY_ROW = new StayRow(AN_EXISTANCE_NUMBER.existanceNumber(),
            Status.REFUSED.name(), 4, RoomPackage.MODEST.name(), 2, null, null, null,
            RefusalReason.NO_COMPATIBLE_ROOM.name(), 0f);
    private static final StayRow ANOTHER_TRAVELLER_STAY_ROW = new StayRow(ANOTHER_EXISTANCE_NUMBER.existanceNumber(),
            Status.BOOKED.name(), 6, RoomPackage.COMFORT.name(), 1, 3, 7, 7, null, 0f);
    private static final List<StayRow> NO_STAY_ROWS = List.of();

    private TravellersPersistenceMapper mapper;

    @BeforeEach
    void setUp() {
        mapper = new TravellersPersistenceMapper();
    }

    @Test
    void givenTravellerRows_whenToDomain_thenEachTravellerHasItsIdentitySpeciesMassAndHomeDimension() {
        Travellers travellers = mapper.toDomain(TRAVELLER_ROWS, NO_STAY_ROWS);

        Traveller traveller = travellers.get(AN_EXISTANCE_NUMBER);
        assertEquals(Set.of(AN_EXISTANCE_NUMBER, ANOTHER_EXISTANCE_NUMBER), travellers.keySet());
        assertEquals(A_TRAVELLER_NAME, traveller.getTravellerName());
        assertEquals(Species.QUIDAM, traveller.getSpecies());
        assertEquals(A_MASS, traveller.getTravellerMassKg());
        assertEquals(HomeDimension.SALARIA, traveller.getHomeDimension());
    }

    @Test
    void givenStayRowsOfTwoTravellers_whenToDomain_thenEachTravellerGetsOnlyItsStaysInOrder() {
        List<StayRow> stayRows = List.of(AN_ENDED_EARLY_STAY_ROW, ANOTHER_TRAVELLER_STAY_ROW, A_REFUSED_STAY_ROW);

        Travellers travellers = mapper.toDomain(TRAVELLER_ROWS, stayRows);

        assertEquals(List.of(Status.ACTIVE, Status.REFUSED), stayStatusesOf(travellers, AN_EXISTANCE_NUMBER));
        assertEquals(List.of(Status.BOOKED), stayStatusesOf(travellers, ANOTHER_EXISTANCE_NUMBER));
    }

    @Test
    void givenStayRowEndedEarly_whenToDomain_thenLastNightIsTheStoredOneNotTheComputedOne() {
        Travellers travellers = mapper.toDomain(TRAVELLER_ROWS, List.of(AN_ENDED_EARLY_STAY_ROW));

        Stay stay = firstStayOf(travellers, AN_EXISTANCE_NUMBER);
        assertEquals(new LastNight(AN_ENDED_EARLY_STAY_ROW.lastNight()), stay.getLastNight());
    }

    @Test
    void givenRefusedStayRow_whenToDomain_thenRoomNumberFirstNightAndLastNightAreNull() {
        Travellers travellers = mapper.toDomain(TRAVELLER_ROWS, List.of(A_REFUSED_STAY_ROW));

        Stay stay = firstStayOf(travellers, AN_EXISTANCE_NUMBER);
        assertNull(stay.getRoomNumber());
        assertNull(stay.getFirstNight());
        assertNull(stay.getLastNight());
    }

    @Test
    void givenRefusedStayRow_whenToDomain_thenRefusalReasonIsRestored() {
        Travellers travellers = mapper.toDomain(TRAVELLER_ROWS, List.of(A_REFUSED_STAY_ROW));

        Stay stay = firstStayOf(travellers, AN_EXISTANCE_NUMBER);
        assertEquals(RefusalReason.NO_COMPATIBLE_ROOM, stay.getRefusalReason());
    }

    @Test
    void givenStayRow_whenToDomain_thenTotalBilledAmountIsRestored() {
        Travellers travellers = mapper.toDomain(TRAVELLER_ROWS, List.of(AN_ENDED_EARLY_STAY_ROW));

        Stay stay = firstStayOf(travellers, AN_EXISTANCE_NUMBER);
        assertEquals(AN_ENDED_EARLY_STAY_ROW.totalBilledAmount(), stay.getTotalBilledAmount().getAmount());
    }

    @Test
    void givenTravellers_whenToTravellerRows_thenReturnsOneRowPerTraveller() {
        Travellers travellers = new Travellers();
        travellers.createTraveller(aTraveller(new Stays()));
        travellers.createTraveller(anotherTraveller());

        List<TravellerRow> rows = mapper.toTravellerRows(travellers);

        assertEquals(Set.of(A_TRAVELLER_ROW, ANOTHER_TRAVELLER_ROW), Set.copyOf(rows));
    }

    @Test
    void givenTravellersWithStays_whenToStayRows_thenReturnsOneRowPerStayWithItsTravellerAndNullsKept() {
        Stays stays = new Stays();
        stays.addStay(anEndedEarlyStay());
        stays.addStay(aRefusedStay());
        Travellers travellers = new Travellers();
        travellers.createTraveller(aTraveller(stays));

        List<StayRow> rows = mapper.toStayRows(travellers);

        assertEquals(List.of(AN_ENDED_EARLY_STAY_ROW, A_REFUSED_STAY_ROW), rows);
    }

    private static List<Status> stayStatusesOf(Travellers travellers, ExistanceNumber existanceNumber) {
        return travellers.get(existanceNumber).getStays().stream().map(Stay::getStatus).toList();
    }

    private static Stay firstStayOf(Travellers travellers, ExistanceNumber existanceNumber) {
        return travellers.get(existanceNumber).getStays().getFirst();
    }

    private static Traveller aTraveller(Stays stays) {
        return new Traveller(AN_EXISTANCE_NUMBER, A_TRAVELLER_NAME, Species.QUIDAM, A_MASS, HomeDimension.SALARIA,
                stays);
    }

    private static Traveller anotherTraveller() {
        return new Traveller(ANOTHER_EXISTANCE_NUMBER, ANOTHER_TRAVELLER_NAME, Species.ONDIN, ANOTHER_MASS,
                HomeDimension.NIMBE, new Stays());
    }

    private static Stay anEndedEarlyStay() {
        return new Stay(Status.ACTIVE, new ReservedAtNight(1), RoomPackage.ROYAL, new StayDuration(5),
                new RoomNumber(7), new FirstNight(2), new LastNight(3), null, new Piece(600f));
    }

    private static Stay aRefusedStay() {
        return new Stay(Status.REFUSED, new ReservedAtNight(4), RoomPackage.MODEST, new StayDuration(2),
                null, null, null, RefusalReason.NO_COMPATIBLE_ROOM, new Piece(0));
    }
}
