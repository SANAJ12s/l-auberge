package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.*;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.DeparturesSummary;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.ServingsSummary;
import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.DepartureFact;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Dormitory;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;

public class TravellerRegistry {

    private static final Comparator<Traveller> BY_NAME_AND_EXISTENCE_NUMBER = Comparator
            .comparing(Traveller::getTravellerName)
            .thenComparing(traveller -> traveller.getExistenceNumber().value());

    private final Map<ExistenceNumber, Traveller> travellers = new HashMap<>();
    private DeparturesSummary departuresSummary = new DeparturesSummary();
    private ServingsSummary servingsSummary = new ServingsSummary();

    public TravellerRegistry() {
    }

    public TravellerRegistry(List<Traveller> knownTravellers) {
        knownTravellers.forEach(this::createTraveller);
    }

    public Traveller findTraveller(ExistenceNumber existenceNumber) {
        Traveller traveller = travellers.get(existenceNumber);

        if (traveller == null) {
            throw new TravellerNotFoundException(existenceNumber.value());
        }

        return traveller;
    }

    public void createTraveller(Traveller traveller) {
        travellers.put(traveller.getExistenceNumber(), traveller);
    }

    public Traveller findOrCreateTraveller(TravellerInfo travellerInfo) {
        ExistenceNumber existenceNumber = travellerInfo.existenceNumber();

        if (!travellers.containsKey(existenceNumber)) {
            travellers.put(existenceNumber, new Traveller(
                    existenceNumber,
                    travellerInfo.travellerName(),
                    travellerInfo.species(),
                    travellerInfo.massKg(),
                    travellerInfo.homeDimension()));
        }

        return travellers.get(existenceNumber);
    }

    public void subscribeAmenity(ExistenceNumber existenceNumber, Amenity amenity, int night,
                                 RejectedAmenities rejectedAmenities) {
        Traveller traveller = travellers.get(existenceNumber);
        if (traveller == null) {
            rejectedAmenities.reject(existenceNumber, amenity.type(), night, AmenityRefusal.STAY_NOT_ONGOING);
            return;
        }

        traveller.subscribeAmenity(amenity, night, rejectedAmenities);
    }

    public List<Traveller> getAll() {
        return List.copyOf(travellers.values());
    }

    public DeparturesSummary getDeparturesSummary() {
        DeparturesSummary snapshot = new DeparturesSummary();
        snapshot.addAllFrom(departuresSummary);
        return snapshot;
    }

    public ServingsSummary getServingsSummary() {
        ServingsSummary snapshot = new ServingsSummary();
        snapshot.addAllFrom(servingsSummary);
        return snapshot;
    }

    public void checkinWaitingTravellers(int night, Dormitory dormitory, FactLog factLog) {
        for (Traveller traveller : travellers.values()) {
            traveller.resetDeparture();
            Stay stay = traveller.findStayStartingAt(night);
            if (stay != null) {
                stay.activate();
                dormitory.checkIn(stay.getRoomNumber(), traveller.getExistenceNumber());
                factLog.addFact(new ArrivalFact(traveller.getExistenceNumber(), traveller.getHomeDimension(),
                        traveller.getTravellerMassKg(), traveller.getSpeciesType()));
            }
        }
    }

    public void checkoutOccupants(int night, Dormitory dormitory, FactLog factLog) {
        departuresSummary = new DeparturesSummary();
        disgustOccupantsOfDirtyRooms(dormitory, night);
        for (Traveller traveller : travellers.values()) {
            Stay stay = traveller.findStayEndingAt(night);
            if (stay != null) {
                departuresSummary.addDeparture(traveller.getDeparture());
                stay.end();
                dormitory.releasePlace(stay.getRoomNumber(), traveller.getExistenceNumber());
                factLog.addFact(new DepartureFact(traveller.getExistenceNumber()));
            }
        }
    }

    public void billOccupants(int night) {
        for (Traveller traveller : travellers.values()) {
            Stay stay = traveller.findStaySpentAt(night);
            if (stay != null) {
                stay.addNightlyFeeToBilledAmount(night);
            }
        }
    }

    public void serveOccupants(Pantry pantry, int night) {
        List<Traveller> orderedTravellers = presentOrderByRoomPackage();
        servingsSummary = new ServingsSummary();
        pantry.recordStockAtServiceTime();
        for (Traveller traveller : orderedTravellers) {
            traveller.serveTraveller(pantry, night, servingsSummary);
        }
    }

    public List<Traveller> presentOrderByRoomPackage() {
        return travellers.values()
                .stream()
                .filter(traveller -> traveller.getCurrentRoomPackage() != null)
                .sorted(Comparator
                        .comparing(Traveller::getCurrentRoomPackage)
                        .thenComparing(BY_NAME_AND_EXISTENCE_NUMBER))
                .toList();
    }

    public List<Traveller> presentInOrder() {
        return travellers.values()
                .stream()
                .filter(Traveller::occupiesARoom)
                .sorted(BY_NAME_AND_EXISTENCE_NUMBER)
                .toList();
    }

    public int demandFor(FoodType foodType, int night) {
        int demand = 0;

        for (Traveller traveller : travellers.values()) {
            if (traveller.occupiesARoom()) {
                demand += traveller.demandFor(foodType, night);
            }
        }
        return demand;
    }

    private void disgustOccupantsOfDirtyRooms(Dormitory dormitory, int night) {
        for (Room room : dormitory.getAll()) {
            if (room.isDirty()) {
                room.getOccupants()
                        .forEach(occupant -> travellers.get(occupant.existenceNumber()).leaveDisgusted(night));
            }
        }
    }
}
