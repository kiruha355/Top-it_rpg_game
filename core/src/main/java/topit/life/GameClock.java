package topit.life;

import static topit.config.GameConfig.DAY_END_MINUTE;
import static topit.config.GameConfig.DAY_START_MINUTE;
import static topit.config.GameConfig.DUSK_START_MINUTE;
import static topit.config.GameConfig.MINUTES_PER_HOUR;
import static topit.config.GameConfig.NIGHT_START_MINUTE;
import static topit.config.GameConfig.REAL_SECONDS_PER_GAME_MINUTE;

public final class GameClock {
    private int day = 1;
    private float minuteOfDay = DAY_START_MINUTE;

    void restore(int day, int minute) {
        this.day = Math.max(1, day);
        minuteOfDay = Math.max(DAY_START_MINUTE, Math.min(DAY_END_MINUTE, minute));
    }

    public void advance(float realSeconds) {
        minuteOfDay = Math.min(DAY_END_MINUTE, minuteOfDay + realSeconds / REAL_SECONDS_PER_GAME_MINUTE);
    }

    public boolean dayOver() {
        return minuteOfDay >= DAY_END_MINUTE;
    }

    public void startNextDay() {
        day++;
        minuteOfDay = DAY_START_MINUTE;
    }

    public int day() {
        return day;
    }

    public int minuteOfDay() {
        return (int) minuteOfDay;
    }

    public String timeText() {
        int minutes = minuteOfDay();
        return String.format("%02d:%02d", minutes / MINUTES_PER_HOUR, minutes % MINUTES_PER_HOUR);
    }

    public LightPhase lightPhase() {
        if (minuteOfDay < DUSK_START_MINUTE) {
            return LightPhase.DAY;
        }
        return minuteOfDay < NIGHT_START_MINUTE ? LightPhase.DUSK : LightPhase.NIGHT;
    }
}
