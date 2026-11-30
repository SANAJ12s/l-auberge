package ca.ulaval.glo4002.inn.domain.travellers.stays;

public record StayPeriod(int firstNight, int lastNight) {

    public boolean startsAt(int night) {
        return firstNight == night;
    }

    public boolean isLastNight(int night) {
        return lastNight == night;
    }

    public boolean isOverBy(int night) {
        return lastNight <= night;
    }

    public boolean contains(int night) {
        return firstNight <= night && night <= lastNight;
    }

    public StayPeriod endingAt(int night) {
        return new StayPeriod(firstNight, night);
    }
}
