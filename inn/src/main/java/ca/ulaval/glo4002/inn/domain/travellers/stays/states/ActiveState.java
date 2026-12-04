package ca.ulaval.glo4002.inn.domain.travellers.stays.states;

import ca.ulaval.glo4002.inn.domain.travellers.stays.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayPeriod;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;

public record ActiveState(StayPeriod stayPeriod) implements StayState {

    @Override
    public Status status() {
        return Status.ACTIVE;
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
        return true;
    }

    @Override
    public boolean startsAt(int night) {
        return false;
    }

    @Override
    public boolean endsAt(int night) {
        return stayPeriod.isOverBy(night);
    }

    @Override
    public boolean isLastNight(int night) {
        return stayPeriod.isLastNight(night);
    }

    @Override
    public boolean hasSpentNight(int night) {
        return stayPeriod.contains(night);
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
        return new EndedState(stayPeriod);
    }

    @Override
    public StayState endEarlyAt(int night) {
        return new ActiveState(stayPeriod.endingAt(night));
    }
}
