package ca.ulaval.glo4002.inn.domain;

import java.util.Objects;

public class Night {

    private int night;

    public Night() {
        night = 0;
    }

    public Night(int night) {
        this.night = night;
    }

    public int getNightNumber() {
        return night;
    }

    public void addANight() {
        night++;
    }

    public void addNights(int number) {
        night += number;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Night night1 = (Night) o;
        return night == night1.night;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(night);
    }
}
