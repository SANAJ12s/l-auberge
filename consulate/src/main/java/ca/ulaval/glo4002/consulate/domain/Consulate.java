package ca.ulaval.glo4002.consulate.domain;


public class Consulate {
    private final NightLogs nightLogs;

    public Consulate() {
        this.nightLogs = new NightLogs();
    }

    public void addNightLog(NightLog nightLog) {
        this.nightLogs.add(nightLog);
    }
}
