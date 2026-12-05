package topit.life;

import org.junit.jupiter.api.Test;
import topit.arcade.MiniGameKind;
import topit.config.GameConfig;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StudentLifeTest {
    private static final long HOUR = 60L * 60L * 1000L;

    private long now = 1_000L;
    private long savedRest;

    private final RestStore store = new RestStore() {
        @Override
        public long loadRestUntilMillis() {
            return savedRest;
        }

        @Override
        public void saveRestUntilMillis(long restUntilMillis) {
            savedRest = restUntilMillis;
        }
    };

    private StudentLife newLife(List<StudyTask> curriculum) {
        return new StudentLife(curriculum, store, () -> now);
    }

    private static List<StudyTask> fourTasks() {
        return Arrays.asList(
            new StudyTask("Лабораторная работа №1", MiniGameKind.SNAKE),
            new StudyTask("Контрольная работа №1", MiniGameKind.BLOCKS),
            new StudyTask("Зачёт №1", MiniGameKind.PLATFORM),
            new StudyTask("Лабораторная работа №2", MiniGameKind.RHYTHM)
        );
    }

    @Test
    void startsWithFiftyRublesFullFoodAndEnergyAndThreeTasks() {
        StudentLife life = newLife(fourTasks());
        assertEquals(50, life.stats().money());
        assertEquals(5f, life.stats().food());
        assertEquals(5, life.stats().energy());
        assertEquals(3, life.plan().activeTasks().size());
    }

    @Test
    void passedTaskPaysHundredAndCostsHalfFood() {
        StudentLife life = newLife(fourTasks());
        assertEquals(StudentLife.TaskResult.PASSED, life.reportResult(MiniGameKind.SNAKE, true));
        assertEquals(150, life.stats().money());
        assertEquals(4.5f, life.stats().food());
        assertEquals(5, life.stats().energy());
        assertFalse(life.isTask(MiniGameKind.SNAKE));
    }

    @Test
    void onlyThirdFailureInSameTaskCostsHalfAHeart() {
        StudentLife life = newLife(fourTasks());
        assertEquals(StudentLife.TaskResult.FAILED, life.reportResult(MiniGameKind.BLOCKS, false));
        life.reportResult(MiniGameKind.BLOCKS, false);
        life.reportResult(MiniGameKind.SNAKE, false);
        assertEquals(5f, life.stats().energy());
        assertEquals(2, life.failedAttempts(MiniGameKind.BLOCKS));
        life.reportResult(MiniGameKind.BLOCKS, false);
        assertEquals(4.5f, life.stats().energy());
        assertEquals(0, life.failedAttempts(MiniGameKind.BLOCKS));
        assertEquals(1, life.failedAttempts(MiniGameKind.SNAKE));
        assertEquals(50, life.stats().money());
        assertTrue(life.isTask(MiniGameKind.BLOCKS));
    }

    @Test
    void gameOutsideTodaysTasksChangesNothing() {
        StudentLife life = newLife(fourTasks());
        assertEquals(StudentLife.TaskResult.FREE_PLAY, life.reportResult(MiniGameKind.CHAMBER, false));
        assertEquals(StudentLife.TaskResult.FREE_PLAY, life.reportResult(MiniGameKind.RHYTHM, true));
        assertEquals(5, life.stats().energy());
        assertEquals(50, life.stats().money());
    }

    @Test
    void zeroHeartsStartRestEvenAfterRestart() {
        StudentLife life = newLife(fourTasks());
        int limit = (int) (GameConfig.MAX_ENERGY / GameConfig.TASK_FAILURE_ENERGY_COST) * GameConfig.FAILURES_PER_PENALTY;
        for (int i = 0; i < limit - 1; i++) {
            life.reportResult(MiniGameKind.BLOCKS, false);
        }
        assertEquals(StudentLife.TaskResult.EXHAUSTED, life.reportResult(MiniGameKind.BLOCKS, false));
        assertEquals(StudentLife.Block.RESTING, life.block());
        assertEquals(now + 3 * HOUR, savedRest);

        StudentLife restarted = newLife(fourTasks());
        assertEquals(StudentLife.Block.RESTING, restarted.block());
        String timeBefore = restarted.clock().timeText();
        restarted.update(60f);
        assertEquals(timeBefore, restarted.clock().timeText());

        now += 3 * HOUR;
        restarted.update(0f);
        assertEquals(StudentLife.Block.NONE, restarted.block());
        assertEquals(5, restarted.stats().energy());
        assertEquals(0L, savedRest);
    }

    @Test
    void foodIsCappedAndRejectedPurchasesNeverChargeMoney() {
        StudentStats stats = new StudentStats();
        assertFalse(CofixFood.CROISSANT.buy(stats));
        assertEquals(50, stats.money());
        stats.rewardSuccess();
        assertTrue(CofixFood.SANDWICH.buy(stats));
        assertEquals(5f, stats.food());
        assertEquals(105, stats.money());
        assertFalse(CofixFood.COMBO.buy(stats));
        stats.rewardSuccess();
        assertFalse(stats.buyFood(206, 1f));
        assertFalse(stats.buyFood(-10, 1f));
        assertEquals(205, stats.money());
        assertEquals(4.5f, stats.food());
    }

    @Test
    void hungryStudentCannotStartTasksUntilFoodIsBought() {
        StudentStats stats = new StudentStats();
        for (int i = 0; i < 10; i++) {
            stats.rewardSuccess();
        }
        assertTrue(stats.hungry());
        assertTrue(stats.buyFood(100, 1.5f));
        assertFalse(stats.hungry());
        assertEquals(950, stats.money());
        assertFalse(stats.buyFood(10_000, 1f));
    }

    @Test
    void unfinishedTasksCarryOverAndNewOnesArriveNextDay() {
        StudentLife life = newLife(fourTasks());
        life.reportResult(MiniGameKind.SNAKE, true);
        life.reportResult(MiniGameKind.BLOCKS, false);
        life.update(30f * 60f);
        assertEquals(2, life.clock().day());
        assertEquals("09:00", life.clock().timeText());
        assertEquals(5, life.stats().energy());
        assertEquals(3, life.plan().activeTasks().size());
        assertTrue(life.isTask(MiniGameKind.BLOCKS));
        assertTrue(life.isTask(MiniGameKind.RHYTHM));
    }

    @Test
    void gameIsWonWhenEveryTaskIsPassed() {
        StudentLife life = newLife(fourTasks());
        life.reportResult(MiniGameKind.SNAKE, true);
        life.reportResult(MiniGameKind.BLOCKS, true);
        life.reportResult(MiniGameKind.PLATFORM, true);
        assertFalse(life.plan().allDone());
        life.startNextDay();
        life.reportResult(MiniGameKind.RHYTHM, true);
        assertTrue(life.plan().allDone());
    }
}
