package ca.ulaval.glo4002.consulate.domain.hearing;

public class NoHearingHeldException extends RuntimeException {

    public NoHearingHeldException() {
        super("no hearing has been held yet");
    }
}
