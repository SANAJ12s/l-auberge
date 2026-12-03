package ca.ulaval.glo4002.consulate.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lane;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.LaneStation;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.files.PassageFileArchive;
import ca.ulaval.glo4002.consulate.domain.hearing.CrossingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.DimensionCrossing;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;
import ca.ulaval.glo4002.consulate.domain.hearing.NoHearingHeldException;

public class Consulate {

    private final NightLogArchive nightLogArchive;
    private final PassageFileArchive passageFileArchive;
    private final DimensionEntryRules dimensionEntryRules;
    private int currentHearing;
    private int lastReadNight;
    private HearingReport lastHearingReport;

    public Consulate() {
        this.nightLogArchive = new NightLogArchive();
        this.passageFileArchive = new PassageFileArchive();
        this.dimensionEntryRules = new DimensionEntryRules();

        this.currentHearing = 0;
        this.lastReadNight = 0;
        this.lastHearingReport = null;
    }

    public Consulate(NightLogArchive nightLogArchive, PassageFileArchive passageFileArchive, DimensionEntryRules dimensionEntryRules,
                     ConsulateStatus status, HearingReport lastHearingReport) {
        this.nightLogArchive = nightLogArchive;
        this.passageFileArchive = passageFileArchive;
        this.dimensionEntryRules = dimensionEntryRules;
        this.currentHearing = status.currentHearing();
        this.lastReadNight = status.lastReadNight();
        this.lastHearingReport = lastHearingReport;
    }

    public Consulate copy() {
        return new Consulate(nightLogArchive.copy(), passageFileArchive.copy(), dimensionEntryRules.copy(), getStatus(),
                lastHearingReport);
    }

    public void addNightLog(NightLog nightLog) {
        nightLogArchive.receive(nightLog);
    }

    public int executeHearing() {
        currentHearing++;
        dimensionEntryRules.applyPendingRules();

        List<Integer> nightsRead = processUnreadNightLogs();
        List<CrossingReport> crossings = executeDimensionCrossings();
        dimensionEntryRules.updateWaitingTravellers(passageFileArchive);

        lastHearingReport = new HearingReport(currentHearing, nightsRead, crossings);

        return currentHearing;
    }

    private List<CrossingReport> executeDimensionCrossings() {
        List<CrossingReport> crossings = new ArrayList<>();

        for (HomeDimension dimension : HomeDimension.values()) {
            LaneStation laneStation = dimensionEntryRules.findEffectiveRulesByDimension(dimension);

            if (laneStation == null) {
                continue;
            }

            for (Lane lane : laneStation.getOpenLanes()) {
                crossings.add(executeDimensionCrossing(dimension, lane));
            }
        }

        return crossings;
    }

    private CrossingReport executeDimensionCrossing(HomeDimension dimension, Lane lane) {
        return new DimensionCrossing(dimension, lane).execute(
                passageFileArchive.getPassageFilesReadyToBoard(dimension, lane.getLaneEntryType()),
                currentHearing);
    }

    private List<Integer> processUnreadNightLogs() {
        List<Integer> nightsRead = new ArrayList<>();

        for (NightLog nightLog : nightLogArchive.getUnreadAfter(lastReadNight)) {
            processNightLog(nightLog);
            nightsRead.add(nightLog.getNight());
        }

        return nightsRead;
    }

    private void processNightLog(NightLog nightLog) {
        for (Fact fact : nightLog.getFacts()) {
            fact.applyTo(passageFileArchive, currentHearing);
        }

        lastReadNight = nightLog.getNight();
    }

    public PassageFile getVisitPassageFile(String existenceNumber, int visit) {
        return passageFileArchive.getVisitPassageFile(existenceNumber, visit);
    }

    public PassageFile getCurrentPassageFile(String existenceNumber) {
        return passageFileArchive.getCurrentPassageFile(existenceNumber);
    }

    public void submitRules(HomeDimension dimension, LaneStation laneStation) {
        dimensionEntryRules.submitRules(dimension, laneStation);
    }

    public Map<HomeDimension, LaneStation> getEffectiveRules() {
        return dimensionEntryRules.getEffectiveRules();
    }

    public ConsulateStatus getStatus() {
        return new ConsulateStatus(currentHearing, nightLogArchive.getLastReceivedNight(), lastReadNight);
    }

    public HearingReport getLastHearingReport() {
        if (lastHearingReport == null) {
            throw new NoHearingHeldException();
        }

        return lastHearingReport;
    }

    public Optional<HearingReport> findLastHearingReport() {
        return Optional.ofNullable(lastHearingReport);
    }

    public List<NightLog> getNightLogs() {
        return nightLogArchive.toList();
    }

    public List<PassageFile> getPassageFiles() {
        return passageFileArchive.getAllPassageFiles();
    }

    public Map<HomeDimension, LaneStation> getPendingRules() {
        return dimensionEntryRules.getPendingRules();
    }
}
