package ca.ulaval.glo4002.inn.domain.travellers.exceptions;

public class StayNotFoundException extends RuntimeException {

    public StayNotFoundException(String existenceNumber) {
        super("no ongoing stay for existence number " + existenceNumber);
    }
}
