package ca.ulaval.glo4002.inn.domain.travellers;

public class Occupant {

    private final ExistenceNumber existenceNumber;
    private final String travellerName;
    private boolean present;

    public Occupant(ExistenceNumber existenceNumber, String travellerName) {
        this.existenceNumber = existenceNumber;
        this.travellerName = travellerName;
    }

    public Occupant(ExistenceNumber existenceNumber, String travellerName, boolean present) {
        this.existenceNumber = existenceNumber;
        this.travellerName = travellerName;
        this.present = present;
    }

    public ExistenceNumber existenceNumber() {
        return existenceNumber;
    }

    public String travellerName() {
        return travellerName;
    }

    public boolean isPresent() {
        return present;
    }

    public void checkIn() {
        present = true;
    }
}
