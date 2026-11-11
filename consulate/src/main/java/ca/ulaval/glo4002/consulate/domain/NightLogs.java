package ca.ulaval.glo4002.consulate.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class NightLogs {

    private static final int NO_NIGHT_RECEIVED = 0;

    private final List<NightLog> nightLogs;

    public NightLogs() {
        this.nightLogs = new ArrayList<>();
    }

    public NightLogs(List<NightLog> nightLogs) {
        this.nightLogs = new ArrayList<>(nightLogs);
    }

    public void receive(NightLog nightLog) {
        int lastReceivedNight = getLastReceivedNight();
        if (nightLog.getNight() <= lastReceivedNight) {
            throw new NightOutOfOrderException(nightLog.getNight(), lastReceivedNight);
        }

        nightLogs.add(nightLog);
    }

    public int getLastReceivedNight() {
        return nightLogs.stream()
                .mapToInt(NightLog::getNight)
                .max()
                .orElse(NO_NIGHT_RECEIVED);
    }

    public List<NightLog> getUnreadAfter(int lastReadNight) {
        return nightLogs.stream()
                .filter(nightLog -> nightLog.getNight() > lastReadNight)
                .sorted(Comparator.comparingInt(NightLog::getNight))
                .toList();
    }

    public NightLogs copy() {
        return new NightLogs(nightLogs);
    }

    public List<NightLog> toList() {
        return List.copyOf(nightLogs);
    }
}
