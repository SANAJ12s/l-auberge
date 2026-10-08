package ca.ulaval.glo4002.inn.domain.rooms.settings;

import ca.ulaval.glo4002.inn.domain.Piece;

public enum RoomPackage {

    ROYAL(300),
    COMFORT(150),
    MODEST(60);

    private final Piece piecesPerNight;

    RoomPackage(double amount) {
        this.piecesPerNight = new Piece(amount);
    }

    public Piece getPiecesPerNight() {
        return piecesPerNight;
    }

    public static RoomPackage fromString(String value) {
        for (RoomPackage roomPackage : RoomPackage.values()) {
            if (roomPackage.toString().equalsIgnoreCase(value)) {
                return roomPackage;
            }
        }
        return null;
    }
}
