package ca.ulaval.glo4002.inn.domain.travellers;

import java.util.Objects;

public record Occupant(ExistanceNumber existanceNumber, TravellerName travellerName) {

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Occupant occupant = (Occupant) o;
        return Objects.equals(existanceNumber, occupant.existanceNumber);
    }


}
