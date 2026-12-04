package ca.ulaval.glo4002.inn.domain.travellers;

public class Occupant {

    private final ExistenceNumber existenceNumber;
    private final String travellerName;
    private final boolean privateRoom;
    private boolean present;

    public Occupant(ExistenceNumber existenceNumber, String travellerName) {
        this(existenceNumber, travellerName, false);
    }

    public Occupant(ExistenceNumber existenceNumber, String travellerName, boolean present) {
        this(existenceNumber, travellerName, present, false);
    }

    public Occupant(ExistenceNumber existenceNumber, String travellerName, boolean present, boolean privateRoom) {
        this.existenceNumber = existenceNumber;
        this.travellerName = travellerName;
        this.present = present;
        this.privateRoom = privateRoom;
    }

    public Occupant copy() {
        return new Occupant(existenceNumber, travellerName, present, privateRoom);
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

    public boolean hasPrivateRoom() {
        return privateRoom;
    }

    public void checkIn() {
        present = true;
    }
}
