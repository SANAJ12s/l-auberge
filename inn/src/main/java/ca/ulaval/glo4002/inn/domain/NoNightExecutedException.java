package ca.ulaval.glo4002.inn.domain;

public class NoNightExecutedException extends RuntimeException {

    public NoNightExecutedException() {
        super("no night has been executed yet");
    }
}
