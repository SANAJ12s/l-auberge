package ca.ulaval.glo4002.consulate.domain;

public class NightOutOfOrderException extends RuntimeException {

    public NightOutOfOrderException(int night, int lastReceivedNight) {
        super(String.format("night %d is not after last received night %d", night, lastReceivedNight));
    }
}
