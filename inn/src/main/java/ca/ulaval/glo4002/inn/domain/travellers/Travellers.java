package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.exceptions.TravellerNotFoundException;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

public class Travellers extends HashMap<ExistenceNumber, Traveller> {

    public Traveller findTraveller(ExistenceNumber existenceNumber) {
        Traveller traveller = get(existenceNumber);

        if (traveller == null) {
            throw new TravellerNotFoundException(existenceNumber.toString());
        }

        return traveller;
    }

    public void createTraveller(Traveller traveller) {
        this.put(traveller.getExistanceNumber(), traveller);
    }

    public Traveller findOrCreateTraveller(Traveller traveller) {
        if (!this.containsKey(traveller.getExistanceNumber())) {
            createTraveller(traveller);
        }

        return findTraveller(traveller.getExistanceNumber());
    }

    public void welcomeWaitingTravellers(int night, Departures departures) {
        departures.clear();
        for (Traveller traveller : values()) {
            traveller.resetDeparture();
            Stay stay = traveller.findStayStartingAt(night);
            if (stay != null) {
                stay.setStatus(Status.ACTIVE);
            }
        }
    }

    public void checkoutOccupants(int night, Rooms rooms, Departures departures) {
        for (Traveller traveller : values()) {
            Stay stay = traveller.findStayEndingAt(night);
            if (stay != null) {
                departures.addDeparture(traveller.getDeparture());
                stay.setStatus(Status.ENDED);
                rooms.get(stay.getRoomNumber()).releasePlace(traveller.getExistanceNumber());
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
        List<Traveller> orderedTravellers = orderByRoomPackage();
        pantry.clearServings();
        for (Traveller traveller : orderedTravellers) {
            traveller.serveTraveller(pantry, night);
        }
    }

    public List<Traveller> orderByRoomPackage() {
        return values().stream()
                .filter(traveller -> traveller.getCurrentRoomPackage() != null)
                .sorted(Comparator
                        .comparing(Traveller::getCurrentRoomPackage)
                        .thenComparing(traveller -> traveller.getTravellerName().travellerName())
                        .thenComparing(traveller -> traveller.getExistanceNumber().existanceNumber()))
                .toList();
    }

}
