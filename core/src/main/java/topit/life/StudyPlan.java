package topit.life;

import static topit.config.GameConfig.TASKS_PER_DAY;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import topit.arcade.MiniGameKind;

public final class StudyPlan {
    private final Deque<StudyTask> upcoming;
    private final List<StudyTask> active = new ArrayList<>();
    private int completedCount;

    public StudyPlan(List<StudyTask> curriculum) {
        this.upcoming = new ArrayDeque<>(curriculum);
    }

    public void releaseNextDay() {
        for (int i = 0; i < TASKS_PER_DAY && !upcoming.isEmpty(); i++) {
            active.add(upcoming.removeFirst());
        }
    }

    public List<StudyTask> activeTasks() {
        return Collections.unmodifiableList(active);
    }

    public StudyTask activeTaskFor(MiniGameKind game) {
        for (StudyTask task : active) {
            if (task.game() == game) {
                return task;
            }
        }
        return null;
    }

    public void complete(StudyTask task) {
        if (active.remove(task)) {
            completedCount++;
        }
    }

    public int completedCount() {
        return completedCount;
    }

    public int upcomingCount() {
        return upcoming.size();
    }

    public boolean allDone() {
        return active.isEmpty() && upcoming.isEmpty();
    }
}
