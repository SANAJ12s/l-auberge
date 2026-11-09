package ca.ulaval.glo4002.consulate.application;

import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.ConsulateStatus;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import ca.ulaval.glo4002.consulate.domain.hearing.HearingReport;
import jakarta.inject.Inject;

public class ConsulateService {

    private final ConsulateRepository repository;

    @Inject
    public ConsulateService(ConsulateRepository repository) {
        this.repository = repository;
    }

    public synchronized void addNightLog(NightLog newNightLog) {
        Consulate consulate = repository.getConsulate();
        consulate.addNightLog(newNightLog);
        repository.save(consulate);
    }

    public synchronized int executeHearing() {
        Consulate consulate = repository.getConsulate();
        int hearingNumber = consulate.executeHearing();
        repository.save(consulate);
        return hearingNumber;
    }

    public PassageFile getCurrentPassageFile(String existenceNumber) {
        Consulate consulate = repository.getConsulate();
        return consulate.getCurrentPassageFile(existenceNumber);
    }

    public PassageFile getVisitPassageFile(String existenceNumber, int visit) {
        Consulate consulate = repository.getConsulate();
        return consulate.getVisitPassageFile(existenceNumber, visit);
    }

    public ConsulateStatus getStatus() {
        Consulate consulate = repository.getConsulate();
        return consulate.getStatus();
    }

    public HearingReport getLastHearingReport() {
        Consulate consulate = repository.getConsulate();
        return consulate.getLastHearingReport();
    }

    public synchronized void submitRules(HomeDimension dimension, Lanes lanes) {
        Consulate consulate = repository.getConsulate();
        consulate.submitRules(dimension, lanes);
        repository.save(consulate);
    }

    public Map<HomeDimension, Lanes> getEffectiveRules() {
        Consulate consulate = repository.getConsulate();
        return consulate.getEffectiveRules();
    }

    public synchronized void applyPendingRules() {
        Consulate consulate = repository.getConsulate();
        consulate.applyPendingRules();
        repository.save(consulate);
    }
}
