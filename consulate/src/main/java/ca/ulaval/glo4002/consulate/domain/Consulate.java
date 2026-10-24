package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;

public class Consulate {

    private final NightLogs nightLogs;
    private final PassageFiles passageFiles;
    private int lastReceivedNight;

    public Consulate() {
        this.nightLogs = new NightLogs();
        this.passageFiles = new PassageFiles();
        this.lastReceivedNight = 0;
    }

    public void addNightLog(NightLog nightLog) {
        if (nightLog.getNight() <= lastReceivedNight) {
            throw new NightOutOfOrderException(nightLog.getNight(), lastReceivedNight);
        }
        this.nightLogs.add(nightLog);
        this.lastReceivedNight = nightLog.getNight();
    }

    public PassageFile getVisitPassageFile(String existenceNumber, int visit) {
        return passageFiles.getVisitPassageFile(existenceNumber, visit);
    }

    public PassageFile getCurrentPassageFile(String existenceNumber) {
        return passageFiles.getCurrentPassageFile(existenceNumber);
    }

    public int getLastReceivedNight() {
        return lastReceivedNight;
    }
}
