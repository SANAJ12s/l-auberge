package ca.ulaval.glo4002.consulate.domain;

public interface ConsulateRepository {

    Consulate getConsulate();

    void save(Consulate consulate);
}
