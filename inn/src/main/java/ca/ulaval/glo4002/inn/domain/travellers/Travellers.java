package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.lastNightSummary.Departures;
import ca.ulaval.glo4002.inn.domain.nightLog.ArrivalFact;
import ca.ulaval.glo4002.inn.domain.nightLog.DepartureFact;
import ca.ulaval.glo4002.inn.domain.nightLog.Facts;
import ca.ulaval.glo4002.inn.domain.pantry.Pantry;
import ca.ulaval.glo4002.inn.domain.rooms.Rooms;
import ca.ulaval.glo4002.inn.domain.rooms.settings.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.Stay;

public class Travellers extends HashMap<ExistanceNumber, Traveller> {

    public Traveller findTraveller(ExistanceNumber existanceNumber) {
        return get(existanceNumber);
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

    public void welcomeWaitingTravellers(int night, Departures departures, Facts facts) {
        departures.clear();
        for (Traveller traveller : values()) {
            traveller.resetDeparture();
            Stay stay = traveller.findStayStartingAt(night);
            if (stay != null) {
                stay.setStatus(Status.ACTIVE);
                facts.addFact(new ArrivalFact(traveller.getExistanceNumber(), traveller.getHomeDimension(),
                        traveller.getTravellerMassKg()));
            }
        }
    }

    public void checkoutOccupants(int night, Rooms rooms, Departures departures, Facts facts) {
        for (Traveller traveller : values()) {
            Stay stay = traveller.findStayEndingAt(night);
            if (stay != null) {
                departures.addDeparture(traveller.getDeparture());
                stay.setStatus(Status.ENDED);
                rooms.get(stay.getRoomNumber()).releasePlace(traveller.getExistanceNumber());
                facts.addFact(new DepartureFact(traveller.getExistanceNumber()));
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
