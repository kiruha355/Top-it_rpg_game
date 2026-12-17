package topit.arcade.platform;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlatformLevelTest {
    @Test public void canJumpAcrossEveryGapAndReachTheFlagOnAllThreeLevels() {
        PlatformLevel level = new PlatformLevel();
        for (int expectedLevel = 1; expectedLevel <= PlatformLevel.TOTAL_LEVELS; expectedLevel++) {
            assertEquals(expectedLevel, level.levelNumber());
            java.util.List<PlatformLevel.Ledge> ledges = level.ledges();
            for (int i = 0; i < ledges.size() - 1; i++) {
                PlatformLevel.Ledge current = ledges.get(i);
                PlatformLevel.Ledge next = ledges.get(i + 1);
                for (int frame = 0; frame < 120 && level.x() < current.right() - 22; frame++) {
                    level.update(1f / 60, 1, false, false);
                }
                level.update(1f / 60, 1, true, true);
                for (int frame = 0; frame < 75; frame++) {
                    int direction = level.x() < next.left() + 8 ? 1 : 0;
                    level.update(1f / 60, direction, false, true);
                }
                assertEquals(next.top(), level.y(), 0.01f);
            }
            level.update(0.6f, 1, false, false);
            assertTrue(level.stageCleared());
            assertTrue(level.score() > 0);
            if (expectedLevel < PlatformLevel.TOTAL_LEVELS) {
                assertTrue(level.canAdvanceLevel());
                assertFalse(level.finished());
                assertTrue(level.advanceLevel());
            }
        }
        assertTrue(level.won());
        assertTrue(level.finished());
    }

    @Test public void coyoteTimeAllowsJumpingShortlyAfterLeavingLedge() {
        PlatformLevel level = new PlatformLevel();
        PlatformLevel.Ledge first = PlatformLevel.LEDGES.get(0);
        for (int frame = 0; frame < 180 && level.x() <= first.right(); frame++) {
            level.update(1f / 60, 1, false, false);
        }
        level.update(0.04f, 1, false, false);
        float beforeJump = level.y();
        level.update(0.1f, 1, true, true);
        assertTrue(level.y() > beforeJump);
    }

    @Test public void jumpBufferTriggersJumpUponLanding() {
        PlatformLevel level = new PlatformLevel();
        PlatformLevel.Ledge first = PlatformLevel.LEDGES.get(0);
        level.update(0.05f, 0, true, false);
        for (int frame = 0; frame < 120 && level.y() > first.top() + 8; frame++) {
            level.update(1f / 60, 0, false, false);
        }
        level.update(0.05f, 0, true, true);
        level.update(0.15f, 0, false, true);
        assertTrue(level.y() > first.top() + 10);
    }

    @Test public void pressingJumpAgainInMidairDoesNotExtendTheJump() {
        PlatformLevel level = new PlatformLevel();
        level.update(0.4f, 0, true, true);
        float nearApex = level.y();
        level.update(0.2f, 0, true, true);
        assertTrue(level.y() < nearApex);
        level.update(0.5f, 0, false, false);
        assertEquals(PlatformLevel.LEDGES.get(0).top(), level.y(), 0.01f);
    }

    @Test public void releasingJumpEarlyMakesALowerArc() {
        PlatformLevel tap = new PlatformLevel();
        PlatformLevel hold = new PlatformLevel();
        tap.update(0.05f, 0, true, true);
        hold.update(0.05f, 0, true, true);
        tap.update(0.2f, 0, false, false);
        hold.update(0.2f, 0, false, true);
        assertTrue(hold.y() > tap.y() + 25);
    }

    @Test public void runnerAcceleratesAndBrakesBeforeStopping() {
        PlatformLevel level = new PlatformLevel();
        float start = level.x();
        level.update(0.1f, 1, false, false);
        float first = level.x() - start;
        level.update(0.1f, 1, false, false);
        float released = level.x();
        assertTrue(released - start - first > first);
        level.update(0.3f, 0, false, false);
        float stopped = level.x();
        assertTrue(stopped > released);
        level.update(0.2f, 0, false, false);
        assertEquals(stopped, level.x(), 0.001f);
    }

    @Test public void walkingOffAnEdgeFallsThroughTheGap() {
        PlatformLevel level = new PlatformLevel();
        level.update(1f, 1, false, false);
        assertTrue(level.finished());
        assertFalse(level.won());
    }
}
