package ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.rejections;

import java.util.ArrayList;
import java.util.List;

import ca.ulaval.glo4002.inn.domain.travellers.ExistenceNumber;
import ca.ulaval.glo4002.inn.domain.travellers.stays.amenities.AmenityType;

public class RejectedAmenities {

    private final List<RejectedAmenity> rejectedAmenities;

    public RejectedAmenities() {
        this.rejectedAmenities = new ArrayList<>();
    }

    public RejectedAmenities(List<RejectedAmenity> rejectedAmenities) {
        this.rejectedAmenities = new ArrayList<>(rejectedAmenities);
    }

    public RejectedAmenities copy() {
        return new RejectedAmenities(rejectedAmenities);
    }

    public void reject(ExistenceNumber existenceNumber, AmenityType amenity, int night, AmenityRefusal reason) {
        rejectedAmenities.add(new RejectedAmenity(existenceNumber, amenity, night, reason));
    }

    public List<RejectedAmenity> getAll() {
        return List.copyOf(rejectedAmenities);
    }
}
