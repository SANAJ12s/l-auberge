package ca.ulaval.glo4002.consulate.domain;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.files.PassageFiles;
import ca.ulaval.glo4002.consulate.domain.hearing.CrossingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.DimensionCrossing;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.NoHearingHeldException;

public class Consulate {

    private final NightLogs nightLogs;
    private final PassageFiles passageFiles;
    private final DimensionEntryRules dimensionEntryRules;
    private int currentHearing;
    private int lastReceivedNight;
    private int lastReadNight;
    private HearingReport lastHearingReport;

    public Consulate() {
        this.nightLogs = new NightLogs();
        this.passageFiles = new PassageFiles();
        this.dimensionEntryRules = new DimensionEntryRules();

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
        dimensionEntryRules.applyPendingRules();

        List<Integer> nightsRead = processUnreadNightLogs();
        List<CrossingReport> crossings = executeDimensionCrossings();

        lastHearingReport = new HearingReport(currentHearing, nightsRead, crossings);

        return currentHearing;
    }

    public void submitEntryRules(Dimension dimension, EntryRules rules) {
        dimensionEntryRules.submitRules(dimension, rules);
    }

    public EntryRules getEffectiveEntryRules(Dimension dimension) {
        return dimensionEntryRules.getEffectiveRules(dimension);
    }

    private List<CrossingReport> executeDimensionCrossings() {
        return Arrays.stream(Dimension.values())
                .map(this::executeDimensionCrossing)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<CrossingReport> executeDimensionCrossing(Dimension dimension) {
        return dimensionEntryRules.findEffectiveRules(dimension)
                .map(rules -> new DimensionCrossing(dimension, rules).execute(
                        passageFiles.getPassageFilesReadyToBoard(toHomeDimension(dimension)),
                        currentHearing));
    }

    private HomeDimension toHomeDimension(Dimension dimension) {
        return switch (dimension) {
            case SALARIA -> HomeDimension.SALARIA;
            case BOUCANIA -> HomeDimension.BOUCANIA;
            case HYLEE -> HomeDimension.HYLEE;
            case NIMBE -> HomeDimension.NIMBE;
            case NOCTAMBULIE -> HomeDimension.NOCTAMBULIE;
            case TESSELLE -> HomeDimension.TESSELLE;
        };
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
