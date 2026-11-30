package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.*;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.lastNightSummary.Servings;
import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.DepartureFact;
import ca.ulaval.glo4002.inn.domain.nightLog.FactLog;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.species.SpeciesType;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.Amenity;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.AmenityRefusal;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections.RejectedAmenities;

public class Travellers {

    private static final Comparator<Traveller> BY_NAME_AND_EXISTENCE_NUMBER = Comparator
            .comparing(Traveller::getTravellerName)
            .thenComparing(traveller -> traveller.getExistenceNumber().value());

    private final Map<ExistenceNumber, Traveller> travellers = new HashMap<>();
    private Departures departures = new Departures();
    private Servings servings = new Servings();

    public Travellers() {
    }

    public Travellers(List<Traveller> knownTravellers) {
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

    public Departures getDepartures() {
        Departures snapshot = new Departures();
        snapshot.addAllFrom(departures);
        return snapshot;
    }

    public Servings getServings() {
        Servings snapshot = new Servings();
        snapshot.addAllFrom(servings);
        return snapshot;
    }

    public void checkinWaitingTravellers(int night, Rooms rooms, FactLog factLog) {
        for (Traveller traveller : travellers.values()) {
            traveller.resetDeparture();
            Stay stay = traveller.findStayStartingAt(night);
            if (stay != null) {
                stay.activate();
                rooms.checkIn(stay.getRoomNumber(), traveller.getExistenceNumber());
                factLog.addFact(new ArrivalFact(traveller.getExistenceNumber(), traveller.getHomeDimension(),
                        traveller.getTravellerMassKg(), traveller.getSpeciesType()));
            }
        }
    }

    public void checkoutOccupants(int night, Rooms rooms, FactLog factLog) {
        departures = new Departures();
        disgustOccupantsOfDirtyRooms(rooms, night);
        for (Traveller traveller : travellers.values()) {
            Stay stay = traveller.findStayEndingAt(night);
            if (stay != null) {
                departures.addDeparture(traveller.getDeparture());
                stay.end();
                rooms.releasePlace(stay.getRoomNumber(), traveller.getExistenceNumber());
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
        servings = new Servings();
        pantry.recordStockAtServiceTime();
        for (Traveller traveller : orderedTravellers) {
            traveller.serveTraveller(pantry, night, servings);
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

    public List<Traveller> presentMetamorphsInOrder() {
        return travellers.values()
                .stream()
                .filter(Traveller::occupiesARoom)
                .filter(Traveller::isMetamorph)
                .sorted(BY_NAME_AND_EXISTENCE_NUMBER)
                .toList();
    }

    public MetamorphTarget selectMetamorphTarget() {
        return travellers.values()
                .stream()
                .filter(Traveller::occupiesARoom)
                .filter(traveller -> !traveller.isMetamorph())
                .min(Comparator.comparingInt(Traveller::getTravellerMassKg)
                        .reversed()
                        .thenComparing(BY_NAME_AND_EXISTENCE_NUMBER))
                .map(model -> new MetamorphTarget(model.getSpeciesType(), model.getExistenceNumber()))
                .orElseGet(() -> new MetamorphTarget(SpeciesType.METAMORPH, null));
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

    private void disgustOccupantsOfDirtyRooms(Rooms rooms, int night) {
        for (Room room : rooms.getAll()) {
            if (room.isDirty()) {
                room.getOccupants()
                        .forEach(occupant -> travellers.get(occupant.existenceNumber()).leaveDisgusted(night));
            }
        }
    }

    public void transform() {
        Traveller target = morphTarget();

        travellers.values().forEach(traveller -> traveller.transform(target));
    }

    private Traveller morphTarget() {
        return travellers.values().stream()
                .filter(Traveller::hasActiveStay)
                .filter(traveller -> !traveller.isAMetamorph())
                .sorted(Comparator
                        .comparing(Traveller::getTravellerMassKg).reversed()
                        .thenComparing(Traveller::getTravellerName))
                .toList().getFirst();
    }
}
