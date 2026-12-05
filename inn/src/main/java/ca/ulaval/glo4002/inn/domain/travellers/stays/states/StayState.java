package ca.ulaval.glo4002.inn.domain.travellers.stays.states;

import ca.ulaval.glo4002.inn.domain.travellers.stays.Status;
import ca.ulaval.glo4002.inn.domain.travellers.stays.StayRefusal;

public interface StayState {

    Status status();

    Integer firstNight();

    Integer lastNight();

    StayRefusal refusalReason();

    boolean isCurrent();

    boolean occupiesRoom();

    boolean startsAt(int night);

    boolean endsAt(int night);

    boolean isLastNight(int night);

    boolean hasSpentNight(int night);

    int nightAmenitiesTakeEffectFrom(int currentNight);

    StayState activate();

    StayState end();

    StayState endEarlyAt(int night);
}
