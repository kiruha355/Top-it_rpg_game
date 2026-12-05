package topit.life;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import topit.config.GameConfig;
import java.util.Objects;
import java.util.function.LongSupplier;
import topit.arcade.MiniGameKind;

public final class StudentLife {
    public enum TaskResult { FREE_PLAY, PASSED, FAILED, EXHAUSTED }

    public enum Block { NONE, RESTING, HUNGRY }

    private final EnumMap<MiniGameKind, Integer> failures = new EnumMap<>(MiniGameKind.class);
    private final long restDuration;
    private final GameClock clock = new GameClock();
    private final StudentStats stats = new StudentStats();
    private final StudyPlan plan;
    private final RestStore restStore;
    private final LongSupplier now;

    public StudentLife(List<StudyTask> curriculum, RestStore restStore, LongSupplier now) {
        this(curriculum, restStore, now, GameConfig.REST_DURATION_MILLIS);
    }

    private StudentLife(List<StudyTask> curriculum, RestStore restStore, LongSupplier now, long restDuration) {
        this.restDuration = restDuration;
        this.plan = new StudyPlan(curriculum);
        this.restStore = Objects.requireNonNull(restStore, "restStore");
        this.now = Objects.requireNonNull(now, "now");
        plan.releaseNextDay();
        stats.continueRest(restStore.loadRestUntilMillis());
        wakeUpIfRested();
    }

    public static StudentLife firstDay() {
        return new StudentLife(List.of(), new RestStore() {
            public long loadRestUntilMillis() { return 0L; }
            public void saveRestUntilMillis(long value) {}
        }, System::currentTimeMillis, GameConfig.FIRST_DAY_REST_MILLIS);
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
        failures.clear();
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
            rewardTask(game);
            return TaskResult.PASSED;
        }
        return failTask(game);
    }

    public int failedAttempts(MiniGameKind game) {
        return failures.getOrDefault(game, 0);
    }

    public void rewardTask(MiniGameKind game) {
        failures.remove(game);
        stats.rewardSuccess();
    }

    public TaskResult failTask(MiniGameKind game) {
        if (block() != Block.NONE) return TaskResult.FREE_PLAY;
        int attempts = failures.merge(game, 1, Integer::sum);
        if (attempts < GameConfig.FAILURES_PER_PENALTY) return TaskResult.FAILED;
        failures.remove(game);
        stats.punishFailure(now.getAsLong(), restDuration);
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
            failures.clear();
            restStore.saveRestUntilMillis(0L);
        }
    }
}
