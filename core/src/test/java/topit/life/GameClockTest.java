package topit.life;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameClockTest {
    @Test
    void startsAtNineAndRunsTwoRealSecondsPerGameMinute() {
        GameClock clock = new GameClock();
        assertEquals("09:00", clock.timeText());
        clock.advance(120f);
        assertEquals("10:00", clock.timeText());
    }

    @Test
    void fullDayFromNineToMidnightTakesThirtyRealMinutes() {
        GameClock clock = new GameClock();
        clock.advance(30f * 60f - 2f);
        assertFalse(clock.dayOver());
        clock.advance(2f);
        assertTrue(clock.dayOver());
        assertEquals("24:00", clock.timeText());
    }

    @Test
    void switchesLightFromDayToDuskToNight() {
        GameClock clock = new GameClock();
        assertEquals(LightPhase.DAY, clock.lightPhase());
        clock.advance(6 * 120f);
        assertEquals(LightPhase.DUSK, clock.lightPhase());
        clock.advance(150 * 2f);
        assertEquals(LightPhase.NIGHT, clock.lightPhase());
    }

    @Test
    void nextDayStartsAtNineAgain() {
        GameClock clock = new GameClock();
        clock.advance(10_000f);
        clock.startNextDay();
        assertEquals(2, clock.day());
        assertEquals("09:00", clock.timeText());
        assertEquals(LightPhase.DAY, clock.lightPhase());
    }
}
