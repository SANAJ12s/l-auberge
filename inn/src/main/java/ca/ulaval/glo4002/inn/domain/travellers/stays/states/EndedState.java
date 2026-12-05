package ca.ulaval.glo4002.inn.domain.travellers.stays.states;

import ca.ulaval.glo4002.inn.domain.travellers.stays.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayPeriod;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;

public record EndedState(StayPeriod stayPeriod) implements StayState {

    @Override
    public Status status() {
        return Status.ENDED;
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
        return this;
    }

    @Override
    public StayState endEarlyAt(int night) {
        return new EndedState(stayPeriod.endingAt(night));
    }
}
