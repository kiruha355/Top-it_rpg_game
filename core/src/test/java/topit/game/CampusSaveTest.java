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
        boolean[] walkable = new boolean[800 * 675];
        java.util.Arrays.fill(walkable, true);
        return new World(3200, 2700, 100, 100, new WalkMask(4, 800, 675, walkable));
    }

    @Test
    void savedCafeVisitReturnsToTheSameDoor() {
        Campus campus = new Campus(yard, hall, cafe, true, null);
        campus.session.player().setPosition(420, 510);
        campus.travel(Campus.Action.CAFE);
        campus.session.player().setPosition(453, 276);
        Campus next = new Campus(yard, hall, cafe, true, CampusSave.decode(campus.snapshot().encode()));
        assertSame(cafe, next.session.world());
        assertEquals(453, next.session.player().x());
        assertEquals(Campus.Action.FOOD, next.nearby());
        next.travel(Campus.Action.EXIT);
        assertSame(yard, next.session.world());
        assertEquals(420, next.session.player().x());
        assertEquals(510, next.session.player().y());
    }

    @Test
    void studyCanBeCompletedWithoutWaitingForMidnight() {
        Campus campus = new Campus(yard, hall, cafe, false, null);
        for (int day = 1; day <= 3; day++) {
            var life = campus.life;
            assertEquals(day, life.clock().day());
            if (day > 1) assertTrue(CofixFood.COMBO.buy(life.stats()));
            for (var task : java.util.List.copyOf(life.plan().activeTasks())) {
                assertEquals(StudentLife.TaskResult.PASSED, life.reportResult(task.game(), true));
            }
            if (day < 3) life.startNextDay();
            campus = new Campus(yard, hall, cafe, false, CampusSave.decode(campus.snapshot().encode()));
        }
        assertTrue(campus.life.plan().allDone());
        assertEquals(9, campus.life.plan().completedCount());
        assertEquals(830, campus.life.stats().money());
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
