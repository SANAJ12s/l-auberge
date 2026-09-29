package ca.ulaval.glo4002.inn.domain;

public interface InnRepository {

    Inn getInn();

    void save(Inn inn);
}
