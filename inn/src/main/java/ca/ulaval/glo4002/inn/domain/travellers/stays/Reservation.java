package ca.ulaval.glo4002.inn.domain.travellers.stays;

public class Reservation {

    private int reservedAtNight;
    private int stayDuration;
    private int firstNight;
    private int lastNight;

    public Reservation(int reservedAtNight, int stayDuration) {
        this.reservedAtNight = reservedAtNight;
        this.stayDuration = stayDuration;
        this.firstNight = findFirstNight();
        this.lastNight = findLastNight();
    }

    public int findFirstNight() {
        return reservedAtNight + 1;
    }

    public int findLastNight() {
        return reservedAtNight + stayDuration + 1;
    }

    public int getReservedAtNight() {
        return reservedAtNight;
    }

    public int getFirstNight() {
        return firstNight;
    }

    public int getLastNight() {
        return lastNight;
    }
}
