package ca.ulaval.glo4002.inn.infrastructure.sql.travellers;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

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

public class TravellersPersistenceMapper {

    public Travellers toDomain(List<TravellerRow> travellerRows, List<StayRow> stayRows) {
        Travellers travellers = new Travellers();
        for (TravellerRow travellerRow : travellerRows) {
            travellers.createTraveller(toTraveller(travellerRow, staysOf(travellerRow.existanceNumber(), stayRows)));
        }
        return travellers;
    }

    public List<TravellerRow> toTravellerRows(Travellers travellers) {
        return travellers.values().stream().map(TravellersPersistenceMapper::toTravellerRow).toList();
    }

    public List<StayRow> toStayRows(Travellers travellers) {
        return travellers.values().stream().flatMap(TravellersPersistenceMapper::stayRowsOf).toList();
    }

    private static Traveller toTraveller(TravellerRow row, Stays stays) {
        return new Traveller(new ExistanceNumber(row.existanceNumber()), new TravellerName(row.travellerName()),
                Species.valueOf(row.species()), new TravellerMassKg(row.massKg()),
                HomeDimension.valueOf(row.homeDimension()), stays);
    }

    private static Stays staysOf(String existanceNumber, List<StayRow> stayRows) {
        return stayRows.stream()
                .filter(stayRow -> stayRow.travellerExistanceNumber().equals(existanceNumber))
                .map(TravellersPersistenceMapper::toStay)
                .collect(Collectors.toCollection(Stays::new));
    }

    private static Stay toStay(StayRow row) {
        return new Stay(Status.valueOf(row.status()), new ReservedAtNight(row.reservedAtNight()),
                RoomPackage.valueOf(row.roomPackage()), new StayDuration(row.stayDuration()),
                mapNullable(row.roomNumber(), RoomNumber::new), mapNullable(row.firstNight(), FirstNight::new),
                mapNullable(row.lastNight(), LastNight::new),
                mapNullable(row.refusalReason(), RefusalReason::valueOf), new Piece(row.totalBilledAmount()));
    }

    private static TravellerRow toTravellerRow(Traveller traveller) {
        return new TravellerRow(traveller.getExistanceNumber().existanceNumber(),
                traveller.getTravellerName().travellerName(), traveller.getSpecies().name(),
                traveller.getTravellerMassKg().massKg(), traveller.getHomeDimension().name());
    }

    private static Stream<StayRow> stayRowsOf(Traveller traveller) {
        String existanceNumber = traveller.getExistanceNumber().existanceNumber();
        return traveller.getStays().stream().map(stay -> toStayRow(existanceNumber, stay));
    }

    private static StayRow toStayRow(String existanceNumber, Stay stay) {
        return new StayRow(existanceNumber, stay.getStatus().name(), stay.getReservedAtNight().night(),
                stay.getRoomPackage().name(), stay.getStayDuration().nights(),
                mapNullable(stay.getRoomNumber(), RoomNumber::roomNumber),
                mapNullable(stay.getFirstNight(), FirstNight::night),
                mapNullable(stay.getLastNight(), LastNight::night),
                mapNullable(stay.getRefusalReason(), RefusalReason::name), stay.getTotalBilledAmount().getAmount());
    }

    private static <T, R> R mapNullable(T value, Function<T, R> conversion) {
        return value == null ? null : conversion.apply(value);
    }
}
