package ca.ulaval.glo4002.consulate.application;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import ca.ulaval.glo4002.consulate.domain.dimensions.Dimension;
import ca.ulaval.glo4002.consulate.domain.dimensions.DimensionEntryRules;
import ca.ulaval.glo4002.consulate.domain.dimensions.EntryRules;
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

    public void submitRules(Dimension dimension, EntryRules rules) {
        Consulate consulate = repository.getConsulate();
        consulate.submitEntryRules(dimension, rules);
        repository.save(consulate);
    }

    public EntryRules getEffectiveRules(Dimension dimension) {
        Consulate consulate = repository.getConsulate();
        return consulate.getEffectiveEntryRules(dimension);
    }

}
