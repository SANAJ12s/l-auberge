package ca.ulaval.glo4002.inn.domain;

public interface InnRepository {

    Inn findInn();

    void save(Inn inn);
}
