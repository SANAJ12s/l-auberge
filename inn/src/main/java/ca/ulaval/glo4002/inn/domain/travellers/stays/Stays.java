package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.util.ArrayList;
import java.util.Optional;

public class Stays {

    private ArrayList<Stay> stays = new ArrayList<>();

    public void addStay(Stay stay) {
        stays.addLast(stay);
    }

    public ArrayList<Stay> getAllStays() {
        return stays;
    }

    public boolean containsActiveOrBookedStay() {
        return stays.stream().anyMatch(Stay::isActiveOrBooked);
    }

    public boolean containsActiveStay() {
        return stays.stream().anyMatch(Stay::isActive);
    }

    public Stay findCurrentStay() {
        return stays.stream()
                .filter(Stay::isActiveOrBooked)
                .findFirst()
                .orElse(null);
    }

    public Stay findStayStartingAt(int night) {
        return stays.stream()
                .filter(stay -> stay.startsAt(night))
                .findFirst()
                .orElse(null);
    }

    public Stay findStayEndingAt(int night) {
        return stays.stream()
                .filter(stay -> stay.endsAt(night))
                .findFirst()
                .orElse(null);
    }

    public Stay findStaySpentAt(int night) {
        return stays.stream()
                .filter(stay -> stay.hasSpentNight(night))
                .findFirst()
                .orElse(null);
    }
}
