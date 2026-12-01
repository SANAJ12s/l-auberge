package ca.ulaval.glo4002.inn.domain.travellers.stays;

import java.math.BigDecimal;

import ca.ulaval.glo4002.inn.domain.Piece;
import ca.ulaval.glo4002.inn.domain.rooms.settings.RoomPackage;

public record Reservation(int reservedAtNight, RoomPackage roomPackage, int stayDuration, boolean privateRoom) {

    private static final BigDecimal PRIVATE_ROOM_RATE_MULTIPLIER = BigDecimal.valueOf(4);

    public Piece baseNightlyRate() {
        Piece packageRate = roomPackage.getPiecesPerNight();
        return privateRoom ? packageRate.multiply(PRIVATE_ROOM_RATE_MULTIPLIER) : packageRate;
    }

    public StayPeriod period() {
        int firstNight = reservedAtNight + 1;
        return new StayPeriod(firstNight, firstNight + stayDuration - 1);
    }
}
