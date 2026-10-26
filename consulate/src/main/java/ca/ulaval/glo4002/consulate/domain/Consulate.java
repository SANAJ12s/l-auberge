package ca.ulaval.glo4002.consulate.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.NoHearingHeldException;

public class Consulate {

    private final NightLogs nightLogs;
    private final PassageFiles passageFiles;
    private int currentHearing;
    private int lastReceivedNight;
    private int lastReadNight;
    private HearingReport lastHearingReport;

    public Consulate() {
        this.nightLogs = new NightLogs();
        this.passageFiles = new PassageFiles();

        this.currentHearing = 0;
        this.lastReceivedNight = 0;
        this.lastReadNight = 0;
        this.lastHearingReport = null;
    }

    public void addNightLog(NightLog nightLog) {
        if (nightLog.getNight() <= lastReceivedNight) {
            throw new NightOutOfOrderException(nightLog.getNight(), lastReceivedNight);
        }
        this.nightLogs.add(nightLog);
        this.lastReceivedNight = nightLog.getNight();
    }

    public int executeHearing() {
        currentHearing++;

        List<Integer> nightsRead = processUnreadNightLogs();

        // TODO :)
        // pending entry ru7les
        // recup les TO_BOARD
        // ----

        lastHearingReport = new HearingReport(currentHearing, nightsRead, List.of(), BigDecimal.ZERO);

        return currentHearing;
    }

    private List<Integer> processUnreadNightLogs() {
        List<Integer> nightsRead = new ArrayList<>();

        nightLogs.sort(Comparator.comparingInt(NightLog::getNight));

        for (NightLog nightLog : nightLogs) {
            if (nightLog.getNight() > lastReadNight) {
                processNightLog(nightLog);
                nightsRead.add(nightLog.getNight());
            }
        }

        return nightsRead;
    }

    private void processNightLog(NightLog nightLog) {
        for (Fact fact : nightLog.getFacts()) {
            processFact(fact);
        }
        lastReadNight = nightLog.getNight();
    }

    private void processFact(Fact fact) {
        if (fact instanceof ArrivalFact arrivalFact) {
            passageFiles.processTravellerArrival(
                    arrivalFact,
                    currentHearing);
        }
        if (fact instanceof DepartureFact departureFact) {
            passageFiles.markTravellerAsReadyToBoard(
                    departureFact);
        }
    }

    public PassageFile getVisitPassageFile(String existenceNumber, int visit) {
        return passageFiles.getVisitPassageFile(existenceNumber, visit);
    }

    public PassageFile getCurrentPassageFile(String existenceNumber) {
        return passageFiles.getCurrentPassageFile(existenceNumber);
    }

    public int getCurrentHearing() {
        return currentHearing;
    }

    public int getLastReadNight() {
        return lastReadNight;
    }

    public ConsulateStatus getStatus() {
        return new ConsulateStatus(currentHearing, lastReceivedNight, lastReadNight);
    }

    public HearingReport getLastHearingReport() {
        if (lastHearingReport == null) {
            throw new NoHearingHeldException();
        }
        return lastHearingReport;
    }

    public int getLastReceivedNight() {
        return lastReceivedNight;
    }
}
