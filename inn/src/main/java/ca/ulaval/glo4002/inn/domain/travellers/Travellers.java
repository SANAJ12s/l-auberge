package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.DepartureFact;
import ca.ulaval.glo4002.inn.domain.nightLog.Facts;
import ca.ulaval.glo4002.inn.domain.pantry.FoodType;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

public class Travellers {

    HashMap<ExistenceNumber, Traveller> travellers = new HashMap<>();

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

    public void checkinWaitingTravellers(int night, Rooms rooms, Departures departures, Facts facts) {
        departures.clearDepartures();
        for (Traveller traveller : travellers.values()) {
            traveller.resetDeparture();
            Stay stay = traveller.findStayStartingAt(night);
            if (stay != null) {
                stay.setStatus(Status.ACTIVE);
                rooms.getRoomByRoomNumber(stay.getRoomNumber()).checkIn(traveller.getExistenceNumber());
                facts.addFact(new ArrivalFact(traveller.getExistenceNumber(), traveller.getHomeDimension(),
                        traveller.getTravellerMassKg(), traveller.getSpecies()));
            }
        }
    }

    public void checkoutOccupants(int night, Rooms rooms, Departures departures, Facts facts) {
        disgustOccupantsOfDirtyRooms(rooms, night);
        for (Traveller traveller : travellers.values()) {
            Stay stay = traveller.findStayEndingAt(night);
            if (stay != null) {
                departures.addDeparture(traveller.getDeparture());
                stay.setStatus(Status.ENDED);
                rooms.getRoomByRoomNumber(stay.getRoomNumber()).releasePlace(traveller.getExistenceNumber());
                facts.addFact(new DepartureFact(traveller.getExistenceNumber()));
            }
        }
    }

    public void billOccupants(int night) {
        for (Traveller traveller : travellers.values()) {
            Stay stay = traveller.findStaySpentAt(night);
            if (stay != null) {
                stay.addNightlyFeeToBilledAmount();
            }
        }
    }

    public void serveOccupants(Pantry pantry, int night) {
        List<Traveller> orderedTravellers = presentOrderByRoomPackage();
        pantry.clearServings();
        pantry.recordStockAtServiceTime();
        for (Traveller traveller : orderedTravellers) {
            traveller.serveTraveller(pantry, night);
        }
    }

    public List<Traveller> presentOrderByRoomPackage() {
        return travellers.values()
                .stream()
                .filter(traveller -> traveller.getCurrentRoomPackage() != null)
                .sorted(Comparator
                        .comparing(Traveller::getCurrentRoomPackage)
                        .thenComparing(Traveller::getTravellerName)
                        .thenComparing(traveller -> traveller.getExistenceNumber().value()))
                .toList();
    }

    public int demandFor(FoodType foodType) {
        int demand = 0;

        for (Traveller traveller : travellers.values()) {
            List<FoodType> suitableFoodTypes = traveller.findSuitableFoodTypes();
            if (traveller.occupiesARoom() && suitableFoodTypes.contains(foodType)) {
                demand += traveller.calculerPortion(suitableFoodTypes.size());
            }
        }
        return demand;
    }

    private void disgustOccupantsOfDirtyRooms(Rooms rooms, int night) {
        List<ExistenceNumber> dirtyTravellersExistenceNumber = rooms.getOccupantsOfDirtyRooms()
                .stream()
                .map(Occupant::existenceNumber)
                .toList();

        for (ExistenceNumber existenceNumber : dirtyTravellersExistenceNumber) {
            travellers.get(existenceNumber).leaveDisgusted(night);
        }
    }

    public List<Traveller> getAllTravellers() {
        return travellers.values().stream().toList();
    }
}
