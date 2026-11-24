package ca.ulaval.glo4002.inn.domain.staff.dispatch;

public interface HousekeepingSite extends Workplace {

    HousekeepingStatus statusAt(int night);

    void prepare(HousekeepingAssignment assignment);
}
