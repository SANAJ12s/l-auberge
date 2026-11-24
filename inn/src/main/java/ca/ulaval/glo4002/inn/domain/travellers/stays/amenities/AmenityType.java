package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities;

public enum AmenityType {

    SET_MENU,
    HALF_BOARD,
    CHOSEN_DIET;

    public static AmenityType fromString(String value) {
        for (AmenityType amenityType : AmenityType.values()) {
            if (amenityType.toString().equalsIgnoreCase(value)) {
                return amenityType;
            }
        }
        return null;
    }
}
