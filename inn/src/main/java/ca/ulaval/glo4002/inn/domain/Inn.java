package ca.ulaval.glo4002.inn.domain;

public class Inn {

    private int currentNight;

    public Inn() {
        this.currentNight = 0;
    }

    public int getCurrentNight() {
        return currentNight;
    }

    public int executeNight() {
        // autre action
        // Les conséquences de la nuit 🧛
        currentNight++;
        return currentNight;
    }
}
