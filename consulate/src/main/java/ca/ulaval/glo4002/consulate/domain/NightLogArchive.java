package ca.ulaval.glo4002.consulate.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class NightLogArchive {

    private static final int NO_NIGHT_RECEIVED = 0;

    private final List<NightLog> nightLogs;

    public NightLogArchive() {
        this.nightLogs = new ArrayList<>();
    }

    public NightLogArchive(List<NightLog> nightLogs) {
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

    public NightLogArchive copy() {
        return new NightLogArchive(nightLogs);
    }

    public List<NightLog> toList() {
        return List.copyOf(nightLogs);
    }
}
