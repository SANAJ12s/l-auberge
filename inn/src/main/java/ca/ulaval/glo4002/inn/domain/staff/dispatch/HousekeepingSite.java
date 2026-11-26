package ca.ulaval.glo4002.inn.domain.staff.dispatch;

public interface HousekeepingSite {

    HousekeepingStatus statusAt(int night);

    void prepare(HousekeepingAssignment assignment);
}
