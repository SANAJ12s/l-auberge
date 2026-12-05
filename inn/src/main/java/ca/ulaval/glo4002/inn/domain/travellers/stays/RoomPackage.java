package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;

public enum RoomPackage {

    ROYAL(new BigDecimal(300.00)),
    COMFORT(new BigDecimal(150.00)),
    MODEST(new BigDecimal(60.00));

    private final Piece piecesPerNight;

    RoomPackage(BigDecimal amount) {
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
