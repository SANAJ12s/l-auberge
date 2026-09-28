package ca.ulaval.glo4002.inn.domain;

public record NightNumber(int value) {

    private static final int FIRST_NIGHT = 0;

    public NightNumber {
        if (value < FIRST_NIGHT) {
            throw new IllegalArgumentException("A night number cannot be negative");
        }
    }

    public static NightNumber first() {
        return new NightNumber(FIRST_NIGHT);
    }

    public NightNumber next() {
        return new NightNumber(value + 1);
    }
}
