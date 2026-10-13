package ca.ulaval.glo4002.consulate.application;

import ca.ulaval.glo4002.consulate.domain.Consulate;
import ca.ulaval.glo4002.consulate.domain.ConsulateRepository;
import ca.ulaval.glo4002.consulate.domain.NightLog;
import jakarta.inject.Inject;

public class ConsulateService {

    private ConsulateRepository repository;

    @Inject
    public ConsulateService(ConsulateRepository repository) {
        this.repository = repository;
    }

    public void addNightLog(NightLog newNightLog) {
        Consulate consulate = repository.getConsulate();
        int lastNightrecieved = consulate.getLastNightLog().getNight();
        int newNightrecieved = newNightLog.getNight();
        if (lastNightrecieved >= newNightrecieved) {
            throw new NightOutOfOrderException(lastNightrecieved, newNightLog.getNight());
        }
        consulate.addNightLog(newNightLog);
        repository.save(consulate);
    }

}
