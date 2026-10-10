package ca.ulaval.glo4002.inn.domain.rooms.settings;

import java.util.Objects;

public record Ambiance(Atmosphere atmosphere, Gravity gravity, Temperature temperature) {

    public boolean isValid() {
        return !(atmosphere == Atmosphere.INVALID || gravity == Gravity.INVALID || temperature == Temperature.INVALID);
    }

    @Override
    public boolean equals(Object other) {
        if (other == null || getClass() != other.getClass()) {
            return false;
        }
        Ambiance ambiance = (Ambiance) other;
        return atmosphere == ambiance.atmosphere && gravity == ambiance.gravity && temperature == ambiance.temperature;
    }

    @Override
    public int hashCode() {
        return Objects.hash(atmosphere, gravity, temperature);
    }
}
