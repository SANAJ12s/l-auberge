package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.HashMap;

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

    public void welcomeWaitingTravellers(int night) {
        for (Traveller traveller : values()) {
            Stay stay = traveller.findStayStartingAt(night);
            if (stay != null) {
                stay.setStatus(Status.ACTIVE);
            }
        }
    }

    public void checkoutOccupants(int night, Rooms rooms) {
        for (Traveller traveller : values()) {
            Stay stay = traveller.findStayEndingAt(night);
            if (stay != null) {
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
}
