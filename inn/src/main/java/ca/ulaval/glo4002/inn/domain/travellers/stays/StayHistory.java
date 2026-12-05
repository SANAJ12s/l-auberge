package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class StayHistory {

    private final List<Stay> stays = new ArrayList<>();

    public StayHistory copy() {
        StayHistory copy = new StayHistory();
        stays.forEach(stay -> copy.addStay(stay.copy()));
        return copy;
    }

    public void addStay(Stay stay) {
        stays.add(stay);
    }

    public List<Stay> getAll() {
        return List.copyOf(stays);
    }

    public boolean hasActiveOrBooked() {
        return stays.stream().anyMatch(Stay::isActiveOrBooked);
    }

    public boolean hasActive() {
        return stays.stream().anyMatch(Stay::isActive);
    }

    public Optional<Stay> findCurrent() {
        return stays.stream()
                .filter(Stay::isActiveOrBooked)
                .findFirst();
    }

    public Stay findCurrentOrLatest() {
        return findCurrent().orElseGet(stays::getLast);
    }

    public Stay findStartingAt(int night) {
        return stays.stream()
                .filter(stay -> stay.startsAt(night))
                .findFirst()
                .orElse(null);
    }

    public Stay findEndingAt(int night) {
        return stays.stream()
                .filter(stay -> stay.endsAt(night))
                .findFirst()
                .orElse(null);
    }

    public Stay findSpentAt(int night) {
        return stays.stream()
                .filter(stay -> stay.hasSpentNight(night))
                .findFirst()
                .orElse(null);
    }
}
