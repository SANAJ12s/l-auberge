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
import ca.ulaval.glo4002.inn.domain.rooms.Room;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

public class Travellers extends HashMap<ExistenceNumber, Traveller> {

    public Traveller findTraveller(ExistenceNumber existenceNumber) {
        Traveller traveller = get(existenceNumber);

        if (traveller == null) {
            throw new TravellerNotFoundException(existenceNumber.value());
        }

        return traveller;
    }

    public void createTraveller(Traveller traveller) {
        this.put(traveller.getExistenceNumber(), traveller);
    }

    public Traveller findOrCreateTraveller(TravellerInfo travellerInfo) {
        ExistenceNumber existenceNumber = travellerInfo.existenceNumber();

        if (!containsKey(existenceNumber)) {
            put(existenceNumber, new Traveller(
                    existenceNumber,
                    travellerInfo.travellerName(),
                    travellerInfo.species(),
                    travellerInfo.massKg(),
                    travellerInfo.homeDimension()));
        }

        return get(existenceNumber);
    }

    public void checkinWaitingTravellers(int night, Rooms rooms, Departures departures, Facts facts) {
        departures.clear();
        for (Traveller traveller : values()) {
            traveller.resetDeparture();
            Stay stay = traveller.findStayStartingAt(night);
            if (stay != null) {
                stay.setStatus(Status.ACTIVE);
                rooms.get(stay.getRoomNumber()).checkIn(traveller.getExistenceNumber());
                facts.addFact(new ArrivalFact(traveller.getExistenceNumber(), traveller.getHomeDimension(),
                        traveller.getTravellerMassKg(), traveller.getSpecies()));
            }
        }
    }

    public void checkoutOccupants(int night, Rooms rooms, Departures departures, Facts facts) {
        disgustOccupantsOfDirtyRooms(rooms, night);
        for (Traveller traveller : values()) {
            Stay stay = traveller.findStayEndingAt(night);
            if (stay != null) {
                departures.addDeparture(traveller.getDeparture());
                stay.setStatus(Status.ENDED);
                rooms.get(stay.getRoomNumber()).releasePlace(traveller.getExistenceNumber());
                facts.addFact(new DepartureFact(traveller.getExistenceNumber()));
            }
        }
    }

    public void billOccupants(int night) {
        for (Traveller traveller : values()) {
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
        return values().stream()
                .filter(traveller -> traveller.getCurrentRoomPackage() != null)
                .sorted(Comparator
                        .comparing(Traveller::getCurrentRoomPackage)
                        .thenComparing(Traveller::getTravellerName)
                        .thenComparing(traveller -> traveller.getExistenceNumber().value()))
                .toList();
    }

    public int demandFor(FoodType foodType) {
        int demand = 0;

        for (Traveller traveller : values()) {
            List<FoodType> suitableFoodTypes = traveller.findSuitableFoodTypes();
            if (traveller.occupiesARoom() && suitableFoodTypes.contains(foodType)) {
                demand += traveller.calculerPortion(suitableFoodTypes.size());
            }
        }
        return demand;
    }

    private void disgustOccupantsOfDirtyRooms(Rooms rooms, int night) {
        for (Room room : rooms.values()) {
            if (room.isDirty()) {
                room.getOccupants().forEach(occupant -> get(occupant.existenceNumber()).leaveDisgusted(night));
            }
        }
    }

}
