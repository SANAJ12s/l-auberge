package ca.ulaval.glo4002.inn.infrastructure.sql.travellers;

public record StayRow(String travellerExistanceNumber, String status, int reservedAtNight, String roomPackage,
        int stayDuration, Integer roomNumber, Integer firstNight, Integer lastNight, String refusalReason,
        float totalBilledAmount) {
}
