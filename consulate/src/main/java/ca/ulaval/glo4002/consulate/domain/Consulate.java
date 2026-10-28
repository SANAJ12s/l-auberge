package ca.ulaval.glo4002.consulate.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.*;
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

    public Consulate(NightLogs nightLogs, PassageFiles passageFiles, DimensionEntryRules dimensionEntryRules,
            ConsulateStatus status, HearingReport lastHearingReport) {
        this.nightLogs = nightLogs;
        this.passageFiles = passageFiles;
        this.dimensionEntryRules = dimensionEntryRules;
        this.currentHearing = status.currentHearing();
        this.lastReceivedNight = status.lastReceivedNight();
        this.lastReadNight = status.lastReadNight();
        this.lastHearingReport = lastHearingReport;
    }

    public void addNightLog(NightLog nightLog) {
        if (nightLog.getNight() <= lastReceivedNight) {
            throw new NightOutOfOrderException(
                    nightLog.getNight(),
                    lastReceivedNight);
        }

        this.nightLogs.add(nightLog);
        this.lastReceivedNight = nightLog.getNight();
    }

    public int executeHearing() {
        currentHearing++;
        dimensionEntryRules.applyPendingRules();

        List<Integer> nightsRead = processUnreadNightLogs();
        List<CrossingReport> crossings = executeDimensionCrossings();
        updateWaitingTravellers();

        lastHearingReport = new HearingReport(
                currentHearing,
                nightsRead,
                crossings);

        return currentHearing;
    }

    private List<CrossingReport> executeDimensionCrossings() {
        List<CrossingReport> crossings = new ArrayList<>();

        for (HomeDimension dimension : HomeDimension.values()) {

            Lanes lanes = dimensionEntryRules.findEffectiveRulesByDimension(dimension);

            if (lanes == null) {
                continue;
            }

            for (Lane lane : lanes.values()) {

                if (lane.getLaneStatus() == LaneStatus.CLOSED) {
                    continue;
                }

                crossings.add(
                        executeDimensionCrossing(
                                dimension,
                                lane));
            }
        }

        return crossings;
    }

    private CrossingReport executeDimensionCrossing(
            HomeDimension dimension,
            Lane lane) {

        EntryRules entryRules = lane.getEntryRules();

        return new DimensionCrossing(
                dimension,
                lane.getLaneEntryType(),
                entryRules).execute(
                        passageFiles.getPassageFilesReadyToBoard(
                                dimension,
                                lane.getLaneEntryType()),
                        currentHearing);
    }

    private void updateWaitingTravellers() {
        for (HomeDimension dimension : HomeDimension.values()) {
            Lanes lanes = dimensionEntryRules.findEffectiveRulesByDimension(dimension);

            if (lanes == null) {
                continue;
            }

            for (LaneEntryType laneType : lanes.keySet()) {
                dimensionEntryRules.setTravellerAmountToCorrespondingLane(
                        dimension,
                        laneType,
                        passageFiles.getPassageFilesReadyToBoard(dimension, laneType).size());
            }
        }
    }

    private List<Integer> processUnreadNightLogs() {
        List<Integer> nightsRead = new ArrayList<>();

        nightLogs.sort(
                Comparator.comparingInt(NightLog::getNight));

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

    public PassageFile getVisitPassageFile(
            String existenceNumber,
            int visit) {

        return passageFiles.getVisitPassageFile(
                existenceNumber,
                visit);
    }

    public PassageFile getCurrentPassageFile(
            String existenceNumber) {

        return passageFiles.getCurrentPassageFile(
                existenceNumber);
    }

    public int getCurrentHearing() {
        return currentHearing;
    }

    public int getLastReadNight() {
        return lastReadNight;
    }

    public void submitRules(
            HomeDimension dimension,
            Lanes lanes) {

        dimensionEntryRules.submitRules(
                dimension,
                lanes);
    }

    public Map<HomeDimension, Lanes> getEffectiveRules() {
        return dimensionEntryRules.getEffectiveRules();
    }

    public void applyPendingRules() {
        dimensionEntryRules.applyPendingRules();
    }

    public ConsulateStatus getStatus() {
        return new ConsulateStatus(
                currentHearing,
                lastReceivedNight,
                lastReadNight);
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

    public Optional<HearingReport> findLastHearingReport() {
        return Optional.ofNullable(lastHearingReport);
    }

    public List<NightLog> getNightLogs() {
        return List.copyOf(nightLogs);
    }

    public List<PassageFile> getPassageFiles() {
        return passageFiles.getAllPassageFiles();
    }

    public Map<HomeDimension, Lanes> getPendingRules() {
        return dimensionEntryRules.getPendingRules();
    }
}
