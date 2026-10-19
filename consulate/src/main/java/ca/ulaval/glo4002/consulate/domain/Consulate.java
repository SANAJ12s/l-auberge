package ca.ulaval.glo4002.consulate.domain;

import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;

public class Consulate {

    private final NightLogs nightLogs;
    private final PassageFiles passageFiles;

    public Consulate() {
        this.nightLogs = new NightLogs();
        this.passageFiles = new PassageFiles();
    }

    public void addNightLog(NightLog nightLog) {
        this.nightLogs.add(nightLog);
    }

    public PassageFile getVisitPassageFile(String existenceNumber, int visit) {
        return passageFiles.getVisitPassageFile(existenceNumber, visit);
    }

    public PassageFile getCurrentPassageFile(String existenceNumber) {
        return passageFiles.getCurrentPassageFile(existenceNumber);
    }
}
