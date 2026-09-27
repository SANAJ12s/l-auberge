package ca.ulaval.glo4002.inn.domain;

public interface InnRepository {
    public abstract Inn findInn();

    public abstract void save(Inn inn);
}
