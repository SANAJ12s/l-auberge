package ca.ulaval.glo4002.consulate.application;

import java.util.Map;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.dimensions.HomeDimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.lanes.Lanes;
import ca.ulaval.glo4002.consulate.domain.files.PassageFile;
import jakarta.inject.Inject;

public class ConsulateService {

    private ConsulateRepository repository;

    @Inject
    public ConsulateService(ConsulateRepository repository) {
        this.repository = repository;
    }

    public void addNightLog(NightLog newNightLog) {
        Consulate consulate = repository.getConsulate();
        // TODO: finish logic here...
        // int lastNightRecieved = consulate.getLastNightLog().getNight();
        // int newNightRecieved = newNightLog.getNight();
        // if (lastNightRecieved >= newNightRecieved) {
        // throw new NightOutOfOrderException(lastNightRecieved,
        // newNightLog.getNight());
        // }
        consulate.addNightLog(newNightLog);
        repository.save(consulate);
    }

    public int executeHearing() {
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

    public void submitRules(HomeDimension dimension, Lanes lanes) {
        Consulate consulate = repository.getConsulate();
        consulate.submitRules(dimension, lanes);
    }

    public Map<HomeDimension, Lanes> getEffectiveRules() {
        Consulate consulate = repository.getConsulate();
        return consulate.getEffectiveRules();
    }

    public void applyPendingRules() {
        Consulate consulate = repository.getConsulate();
        consulate.applyPendingRules();
    }

}
