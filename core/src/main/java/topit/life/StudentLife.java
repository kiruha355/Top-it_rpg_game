package topit.life;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.function.LongSupplier;
import topit.arcade.MiniGameKind;

public final class StudentLife {
    public enum TaskResult { FREE_PLAY, PASSED, FAILED, EXHAUSTED }

    public enum Block { NONE, RESTING, HUNGRY }

    private final GameClock clock = new GameClock();
    private final StudentStats stats = new StudentStats();
    private final StudyPlan plan;
    private final RestStore restStore;
    private final LongSupplier now;

    public StudentLife(List<StudyTask> curriculum, RestStore restStore, LongSupplier now) {
        this.plan = new StudyPlan(curriculum);
        this.restStore = Objects.requireNonNull(restStore, "restStore");
        this.now = Objects.requireNonNull(now, "now");
        plan.releaseNextDay();
        stats.continueRest(restStore.loadRestUntilMillis());
        wakeUpIfRested();
    }

    public void update(float realSeconds) {
        wakeUpIfRested();
        if (resting() || plan.allDone()) {
            return;
        }
        clock.advance(realSeconds);
        if (clock.dayOver()) {
            startNextDay();
        }
    }

    public void startNextDay() {
        clock.startNextDay();
        stats.sleepAtHome();
        plan.releaseNextDay();
    }

    public Block block() {
        if (resting()) {
            return Block.RESTING;
        }
        return stats.hungry() ? Block.HUNGRY : Block.NONE;
    }

    public boolean isTask(MiniGameKind game) {
        return plan.activeTaskFor(game) != null;
    }

    public TaskResult reportResult(MiniGameKind game, boolean passed) {
        StudyTask task = plan.activeTaskFor(game);
        if (task == null || block() != Block.NONE) {
            return TaskResult.FREE_PLAY;
        }
        if (passed) {
            plan.complete(task);
            stats.rewardSuccess();
            return TaskResult.PASSED;
        }
        stats.punishFailure(now.getAsLong());
        if (resting()) {
            restStore.saveRestUntilMillis(stats.restUntilMillis());
            return TaskResult.EXHAUSTED;
        }
        return TaskResult.FAILED;
    }

    public boolean resting() {
        return stats.resting(now.getAsLong());
    }

    public long restUntilMillis() {
        return stats.restUntilMillis();
    }

    public String restUntilText() {
        return Instant.ofEpochMilli(stats.restUntilMillis())
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public GameClock clock() {
        return clock;
    }

    public StudentStats stats() {
        return stats;
    }

    public StudyPlan plan() {
        return plan;
    }

    private void wakeUpIfRested() {
        if (stats.wakeUpIfRested(now.getAsLong())) {
            restStore.saveRestUntilMillis(0L);
        }
    }
}
