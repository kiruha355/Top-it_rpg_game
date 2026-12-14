package topit.life;

import java.util.EnumMap;
import java.util.List;
import topit.config.GameConfig;
import topit.arcade.MiniGameKind;

public final class StudentLife {
    public enum TaskResult { FREE_PLAY, PASSED, FAILED, EXHAUSTED }

    public enum Block { NONE, RESTING, HUNGRY }

    private final EnumMap<MiniGameKind, Integer> failures = new EnumMap<>(MiniGameKind.class);
    private final GameClock clock = new GameClock();
    private final StudentStats stats = new StudentStats();
    private final StudyPlan plan;
    private float restSeconds;

    public StudentLife(List<StudyTask> curriculum) {
        plan = new StudyPlan(curriculum);
        plan.releaseNextDay();
    }

    public static final class Progress {
        int day, minute, money;
        float food, energy, rest;
        int[] completed;
        int[] attempts;
    }

    public Progress progress() {
        Progress p = new Progress();
        p.day = clock.day();
        p.minute = clock.minuteOfDay();
        p.money = stats.money();
        p.food = stats.food();
        p.energy = stats.energy();
        p.rest = restSeconds;
        p.completed = plan.completedIds();
        p.attempts = new int[MiniGameKind.values().length];
        for (MiniGameKind game : MiniGameKind.values()) p.attempts[game.ordinal()] = failedAttempts(game);
        return p;
    }

    public void restore(Progress p) {
        clock.restore(p.day, p.minute);
        stats.restore(p.money, p.food, p.energy);
        restSeconds = Math.min(GameConfig.REST_SECONDS, p.rest);
        if (stats.energy() == 0 && !resting()) stats.restoreEnergy();
        plan.restore(clock.day(), p.completed);
        for (MiniGameKind game : MiniGameKind.values()) {
            int index = game.ordinal();
            if (index < p.attempts.length) failures.put(game, p.attempts[index]);
        }
    }

    public static StudentLife firstDay() {
        return new StudentLife(List.of());
    }

    public void update(float seconds) {
        if (resting()) {
            recover(seconds);
        } else if (!plan.allDone()) {
            clock.advance(seconds);
            if (clock.dayOver()) startNextDay();
        }
    }

    public void recover(float seconds) {
        if (!resting()) return;
        restSeconds = Math.max(0, restSeconds - seconds);
        if (!resting()) stats.restoreEnergy();
    }

    public boolean canEndDay() {
        return !resting() && plan.activeTasks().isEmpty() && plan.upcomingCount() > 0;
    }

    public void startNextDay() {
        if (!canEndDay() && !clock.dayOver()) return;
        clock.startNextDay();
        failures.clear();
        stats.restoreEnergy();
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
        stats.punishFailure();
        if (stats.energy() > 0) return TaskResult.FAILED;
        restSeconds = GameConfig.REST_SECONDS;
        return TaskResult.EXHAUSTED;
    }

    public boolean resting() {
        return restSeconds > 0;
    }

    public String restText() {
        return "Отдых. Осталось " + (int) Math.ceil(restSeconds) + " сек.";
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
}
