package ca.ulaval.glo4002.inn.domain.travellers.stays.states;

import ca.ulaval.glo4002.inn.domain.travellers.stays.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayPeriod;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;

public record BookedState(StayPeriod stayPeriod) implements StayState {

    @Override
    public Status status() {
        return Status.BOOKED;
    }

    @Override
    public Integer firstNight() {
        return stayPeriod.firstNight();
    }

    @Override
    public Integer lastNight() {
        return stayPeriod.lastNight();
    }

    @Override
    public StayRefusal refusalReason() {
        return null;
    }

    @Override
    public boolean isCurrent() {
        return true;
    }

    @Override
    public boolean occupiesRoom() {
        return false;
    }

    @Override
    public boolean startsAt(int night) {
        return stayPeriod.startsAt(night);
    }

    @Override
    public boolean endsAt(int night) {
        return false;
    }

    @Override
    public boolean isLastNight(int night) {
        return stayPeriod.isLastNight(night);
    }

    @Override
    public boolean hasSpentNight(int night) {
        return false;
    }

    @Override
    public int nightAmenitiesTakeEffectFrom(int currentNight) {
        return stayPeriod.firstNight();
    }

    @Override
    public StayState activate() {
        return new ActiveState(stayPeriod);
    }

    @Override
    public StayState end() {
        return this;
    }

    @Override
    public StayState endEarlyAt(int night) {
        return new BookedState(stayPeriod.endingAt(night));
    }
}
