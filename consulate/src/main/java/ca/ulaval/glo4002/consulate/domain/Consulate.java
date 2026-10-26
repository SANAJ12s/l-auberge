package ca.ulaval.glo4002.consulate.domain;

import java.util.Comparator;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;

public class Consulate {

    private final NightLogs nightLogs;
    private final PassageFiles passageFiles;
    private final DimensionEntryRules dimensionEntryRules;
    private int currentHearing;
    private int lastReadNight;

    public Consulate() {
        this.nightLogs = new NightLogs();
        this.passageFiles = new PassageFiles();
        this.dimensionEntryRules = new DimensionEntryRules();

        this.currentHearing = 0;
        this.lastReadNight = 0; // currentNight 0
    }

    public void addNightLog(NightLog nightLog) {
        this.nightLogs.add(nightLog);
    }

    public int executeHearing() {
        currentHearing++;

        processUnreadNightLogs();

        // TODO :)
        // pending entry ru7les
        // recup les TO_BOARD
        // ----

        return currentHearing;
    }

    private void processUnreadNightLogs() {

        nightLogs.sort(Comparator.comparingInt(NightLog::getNight));

        for (NightLog nightLog : nightLogs) {
            if (nightLog.getNight() > lastReadNight) {
                processNightLog(nightLog);
            }
        }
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

    public void submitRules(HomeDimension dimension, Lanes lanes) {
        dimensionEntryRules.submitRules(dimension, lanes);
    }

    public Map<HomeDimension, Lanes> getEffectiveRules() {
        return dimensionEntryRules.getEffectiveRules();
    }

    /**
     * Activates the latest pending entry rules for each dimension.
     *
     * Must be called once at the beginning of each hearing, before opening
     * dimension passages. A dimension without rules must not fail the hearing: the
     * hearing should rely on DimensionEntryRules#findEffectiveRules.
     *
     * TODO: Integrate with Execute a hearing when available.
     */
    public void applyPendingRules() {
        dimensionEntryRules.applyPendingRules();
    }
}
