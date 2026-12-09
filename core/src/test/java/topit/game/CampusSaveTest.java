package topit.game;

import org.junit.jupiter.api.Test;
import topit.arcade.MiniGameKind;
import topit.life.CofixFood;
import topit.life.StudentLife;
import topit.world.WalkMask;
import topit.world.World;

import static org.junit.jupiter.api.Assertions.*;

class CampusSaveTest {
    private final World yard = room(), hall = room(), cafe = room();

    private static World room() {
        return new World(3200, 2700, 100, 100, new WalkMask(4, 800, 675, new boolean[800 * 675]));
    }

    @Test
    void restoresStudyAssignmentsStatsAndAttemptsAfterReload() {
        var life = new StudentLife(StorySetup.createCurriculum());
        var session = StorySetup.createSession(yard, hall, cafe);
        life.reportResult(MiniGameKind.SNAKE, true);
        life.reportResult(MiniGameKind.PLATFORM, true);
        life.update(1800);
        life.reportResult(MiniGameKind.RHYTHM, false);
        assertTrue(CofixFood.CROISSANT.buy(life.stats()));
        String data = CampusSave.capture(session, life, yard, hall).encode();
        var restored = new StudentLife(StorySetup.createCurriculum());
        var next = StorySetup.createSession(yard, hall, cafe);
        CampusSave.decode(data).restore(next, restored, yard, hall, cafe);
        assertEquals(2, restored.clock().day());
        assertEquals(2, restored.plan().completedCount());
        assertEquals(4, restored.plan().activeTasks().size());
        assertEquals(1, restored.failedAttempts(MiniGameKind.RHYTHM));
        assertEquals(225, restored.stats().money());
        assertEquals(4, restored.stats().food());
        assertTrue(restored.isTask(MiniGameKind.SNAKE));
        assertFalse(restored.isTask(MiniGameKind.PLATFORM));
    }
}
