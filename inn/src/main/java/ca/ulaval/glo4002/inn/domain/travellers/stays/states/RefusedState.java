package ca.ulaval.glo4002.inn.domain.travellers.stays.states;

import ca.ulaval.glo4002.inn.domain.travellers.stays.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;

public record RefusedState(StayRefusal refusalReason) implements StayState {

    @Override
    public Status status() {
        return Status.REFUSED;
    }

    @Override
    public Integer firstNight() {
        return null;
    }

    @Override
    public Integer lastNight() {
        return null;
    }

    @Override
    public boolean isCurrent() {
        return false;
    }

    @Override
    public boolean occupiesRoom() {
        return false;
    }

    @Override
    public boolean startsAt(int night) {
        return false;
    }

    @Override
    public boolean endsAt(int night) {
        return false;
    }

    @Override
    public boolean isLastNight(int night) {
        return false;
    }

    @Override
    public boolean hasSpentNight(int night) {
        return false;
    }

    @Override
    public int nightAmenitiesTakeEffectFrom(int currentNight) {
        return currentNight + 1;
    }

    @Override
    public StayState activate() {
        return this;
    }

    @Override
    public StayState end() {
        return this;
    }

    @Override
    public StayState endEarlyAt(int night) {
        return this;
    }
}
