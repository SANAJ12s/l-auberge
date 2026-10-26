package ca.ulaval.glo4002.consulate.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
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
        executePendingRules();
        embarkAllTravellers();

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

    private void executePendingRules() {
        dimensionEntryRules.applyPendingRules();
    }

    private void embarkAllTravellers() {
        for (Dimension dimension : Dimension.values()) {
            dimensionEntryRules.findEffectiveRules(dimension)
                    .ifPresent(
                            rules -> embarkDimensionTravellers(attributeEntriesToDimension(dimension, rules), rules));
        }
    }

    private List<PassageFile> attributeEntriesToDimension(Dimension dimension, EntryRules rules) {
        return passageFiles.getPassageFilesReadyToBoard(dimension)
                .stream()
                .limit(rules.getEntryQuota())
                .toList();
    }

    private void embarkDimensionTravellers(List<PassageFile> chosenPassengers, EntryRules rules) {
        if (chosenPassengers.isEmpty()) {
            return;
        }

        BigDecimal individualFee = feeToPayPerTraveller(rules.getCrossingFee(), chosenPassengers.size());

        chosenPassengers.forEach(passageFile -> passageFile
                .markAsBoarded(currentHearing, individualFee));
    }

    private BigDecimal feeToPayPerTraveller(BigDecimal dimensionOpeningFee, int boardedCount) {
        return dimensionOpeningFee.divide(BigDecimal.valueOf(boardedCount), 2, RoundingMode.HALF_UP);
    }

    public void submitEntryRules(Dimension dimension, EntryRules rules) {
        dimensionEntryRules.submitRules(dimension, rules);
    }

    public EntryRules getEffectiveEntryRules(Dimension dimension) {
        return dimensionEntryRules.getEffectiveRules(dimension);
    }
}
