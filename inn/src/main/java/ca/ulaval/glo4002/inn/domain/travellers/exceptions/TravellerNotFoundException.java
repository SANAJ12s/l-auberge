package ca.ulaval.glo4002.inn.domain.travellers.exceptions;

public class TravellerNotFoundException extends RuntimeException {

    public TravellerNotFoundException(String existenceNumber) {
        super("traveller with existence number " + existenceNumber + " not found");
    }
}
