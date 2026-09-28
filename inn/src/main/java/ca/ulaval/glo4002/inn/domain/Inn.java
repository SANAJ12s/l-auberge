package ca.ulaval.glo4002.inn.domain;

public class Inn {

    private NightNumber currentNight;

    public Inn() {
        this.currentNight = NightNumber.first();
    }

    public NightNumber getCurrentNight() {
        return currentNight;
    }

    public NightNumber executeNight() {
        // autre action
        // Les conséquences de la nuit 🧛
        currentNight = currentNight.next();
        return currentNight;
    }
}
